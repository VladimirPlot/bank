package gigabank.accountmanagement.service.analytics;

import gigabank.accountmanagement.annotation.LogExecutionTime;
import gigabank.accountmanagement.entity.*;
import gigabank.accountmanagement.service.category.CategoryService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsServiceImpl implements AnalyticsService {

    private static final EnumSet<TransactionType> SPENDING_TYPES = EnumSet.of(
            TransactionType.PAYMENT_BY_CARD,
            TransactionType.PAYMENT_BY_WALLET,
            TransactionType.WITHDRAWAL,
            TransactionType.TRANSFER_OUT
    );

    private final CategoryService categoryService;

    public AnalyticsServiceImpl(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    //Вывод суммы потраченных средств на категорию X за последний месяц со счета Y
    @Override
    @LogExecutionTime
    public BigDecimal getMonthlySpendingByCategory(BankAccount bankAccount, String categoryName) {
        if (bankAccount == null || !categoryService.checkCategory(categoryName)) {
            return BigDecimal.ZERO;
        }

        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        String normalizedCategory = normalize(categoryName);

        return bankAccount.getTransactions().stream()
                .filter(AnalyticsServiceImpl::isSpending)
                .filter(transaction -> normalize(transaction.getCategory()).equals(normalizedCategory))
                .filter(transaction -> !transaction.getCreatedAt().isBefore(oneMonthAgo))
                .map(transaction -> transaction.getAmount().abs())
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    //Вывод информации о том, сколько было потрачено средств на N категорий за последний месяц со всех счетов
    @Override
    public Map<String, BigDecimal> getMonthlySpendingByCategories(User user, Set<String> requestedCategories) {
        if (user == null || requestedCategories == null || requestedCategories.isEmpty()) {
            return Map.of();
        }

        Set<String> existingCategoriesNormalized = requestedCategories.stream()
                .filter(Objects::nonNull)
                .map(this::normalize)
                .filter(name -> !name.isEmpty())
                .filter(categoryService::checkCategory)
                .collect(Collectors.toSet());

        if (existingCategoriesNormalized.isEmpty()) {
            return Map.of();
        }

        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(AnalyticsServiceImpl::isSpending)
                .filter(transaction -> existingCategoriesNormalized.contains(normalize(transaction.getCategory())))
                .filter(transaction -> !transaction.getCreatedAt().isBefore(oneMonthAgo))
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().trim(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                transaction -> transaction.getAmount().abs(),
                                BigDecimal::add
                        )
                ));
    }

    //Вывод истории операций по всем счетам и по всем категориям от наибольшей к наименьшей
    @Override
    public LinkedHashMap<String, List<Transaction>> getTransactionHistorySortedByAmount(User user) {
        if (user == null || user.getBankAccounts().isEmpty()) {
            return new LinkedHashMap<>();
        }

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(AnalyticsServiceImpl::isSpending)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().trim(),
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing((Transaction tx) -> tx.getAmount().abs()).reversed())
                                        .toList()
                        )
                ));
    }

    //Вывод последних N транзакций пользователя
    @Override
    public List<Transaction> getLastNTransactions(User user, int limit) {
        if (user == null || limit <= 0) {
            return List.of();
        }

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .sorted(Comparator.comparing(Transaction::getCreatedAt).reversed())
                .limit(limit)
                .toList();
    }

    //Вывод топ-N самых больших платежных транзакций пользователя
    @Override
    @LogExecutionTime
    public PriorityQueue<Transaction> getTopNLargestTransactions(User user, int limit) {
        Comparator<Transaction> byAbsAmountDesc =
                Comparator.comparing((Transaction tx) -> tx.getAmount().abs()).reversed();

        if (user == null || limit <= 0) {
            return new PriorityQueue<>(byAbsAmountDesc);
        }

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(AnalyticsServiceImpl::isSpending)
                .sorted(byAbsAmountDesc)
                .limit(limit)
                .collect(Collectors.toCollection(() -> new PriorityQueue<>(byAbsAmountDesc)));
    }

    private static boolean isSpending(Transaction transaction) {
        return SPENDING_TYPES.contains(transaction.getType());
    }

    private String normalize(String name) {
        if (name == null) return "";
        return name.trim().toLowerCase(Locale.ROOT);
    }
}