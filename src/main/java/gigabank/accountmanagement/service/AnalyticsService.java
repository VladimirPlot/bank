package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {

    private final CategoryService categoryService;

    public AnalyticsService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    //Вывод суммы потраченных средств на категорию X за последний месяц со счета Y
    public BigDecimal getMonthlySpendingByCategory(BankAccount bankAccount, String category) {
        if (bankAccount == null || !categoryService.checkCategory(category)) {
            return BigDecimal.ZERO;
        }
        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);

        return bankAccount.getTransactions().stream()
                .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
                .filter(transaction -> transaction.getCategory().equalsIgnoreCase(category))
                .filter(transaction -> transaction.getCreatedAt().isAfter(monthAgo))
                .map(transaction -> transaction.getAmount().abs())
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    //Вывод информации о том, сколько было потрачено средств на N категорий за последний месяц со всех счетов
    public Map<String, BigDecimal> getMonthlySpendingByCategories(User user, Set<String> categories) {
        if (user == null || categories == null || categories.isEmpty()) {
            return Map.of();
        }

        Set<String> existing = categories.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(categoryService::checkCategory)
                .map(s -> s.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        if (existing.isEmpty()) {
            return Map.of();
        }

        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
                .filter(transaction -> existing.contains(transaction.getCategory().trim().toLowerCase(Locale.ROOT)))
                .filter(transaction -> transaction.getCreatedAt().isAfter(monthAgo))
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().trim(),
                        Collectors.reducing(
                                BigDecimal.ZERO, t -> t.getAmount().abs(), BigDecimal::add)
                ));
    }

    //Вывод истории операций по всем счетам и по всем категориям от наибольшей к наименьшей
    public LinkedHashMap<String, List<Transaction>> getTransactionHistorySortedByAmount(User user) {
        if (user == null) {
            return new LinkedHashMap<>();
        }
        if (user.getBankAccounts().isEmpty()) {
            return new LinkedHashMap<>();
        }

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCategory().trim(),
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing((Transaction tr) -> tr.getAmount().abs()).reversed())
                                        .toList()
                        )
                ));
    }

    //Вывод последних N транзакций пользователя
    public List<Transaction> getLastNTransactions(User user, int n) {
        if (user == null || n <= 0) {
            return List.of();
        }

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .sorted(Comparator.comparing(Transaction::getCreatedAt).reversed())
                .limit(n)
                .toList();
    }

    //Вывод топ-N самых больших платежных транзакций пользователя
    public PriorityQueue<Transaction> getTopNLargestTransactions(User user, int n) {
        Comparator<Transaction> byAbsDesc =
                Comparator.comparing((Transaction tr) -> tr.getAmount().abs()).reversed();
        if (user == null || n <= 0) {
            return new PriorityQueue<>(byAbsDesc);
        }

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
                .sorted(byAbsDesc)
                .limit(n)
                .collect(Collectors.toCollection(() -> new PriorityQueue<>(byAbsDesc)));
    }
}