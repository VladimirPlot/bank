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
    //**Описание**: Метод возвращает сумму потраченных средств на указанную категорию за последний месяц.
    //**Условия**:
    //- Учитываются только транзакции типа `PAYMENT`.
    //- Если категория не существует или счет равен `null`, метод возвращает `BigDecimal.ZERO`.
    //- Транзакции старше одного месяца от текущей даты не учитываются.
    public BigDecimal getMonthlySpendingByCategory(BankAccount bankAccount, String category) {
        if (bankAccount == null || !categoryService.checkCategory(category)) {
            return BigDecimal.ZERO;
        }
        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);

        return bankAccount.getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.PAYMENT)
                .filter(t -> t.getCategory().equalsIgnoreCase(category))
                .filter(t -> t.getCreatedAt().isAfter(monthAgo))
                .map(Transaction::getAmount)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    //Вывод информации о том, сколько было потрачено средств на N категорий за последний месяц со всех счетов
    //Описание**: Метод возвращает `Map`, где ключом является категория, а значением — сумма потраченных средств за последний месяц.
    // - **Условия**:
    // - Учитываются только транзакции типа `PAYMENT`.
    // - Если пользователь равен `null` или категории не существуют, метод возвращает пустую `Map`.
    public Map<String, BigDecimal> getMonthlySpendingByCategories(User user, Set<String> categories) {
        if (user == null || !categoryService.checkCategory(categories)) {
            return Map.of();
        }

        Set<String> checkedCategories = categories.stream()
                .filter(Objects::nonNull)
                .map(c -> c.trim().toLowerCase())
                .collect(Collectors.toSet());

        LocalDateTime monthAgo = LocalDateTime.now().minusMonths(1);
        
        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(t -> t.getType() == TransactionType.PAYMENT)
                .filter(t -> t.getCategory() != null)
                .filter(t -> checkedCategories.contains(t.getCategory().trim().toLowerCase()))
                .filter(t -> t.getCreatedAt().isAfter(monthAgo))
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().trim(), // группируем по "чистому" названию
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }

    //Вывод истории операций по всем счетам и по всем категориям от наибольшей к наименьшей
    // **Описание** : Метод возвращает `LinkedHashMap`, где ключом является категория, а значением — список транзакций, отсортированных по сумме от наибольшей к наименьшей.
    // - **Условия**:
    // - Учитываются только транзакции типа `PAYMENT`.
    // - Если пользователь равен `null`, метод возвращает пустую `TreeMap`.
    public LinkedHashMap<String, List<Transaction>> getTransactionHistorySortedByAmount(User user) {
        if(user == null) {
            return new LinkedHashMap<>();
        }

        LinkedHashMap<String, List<Transaction>> result = user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .filter(transaction -> transaction.getType() == TransactionType.PAYMENT)
                .collect(Collectors.groupingBy(
                        k -> k.getCategory().trim(),
                        LinkedHashMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing(Transaction::getAmount).reversed())
                                        .toList()
                        )
                ));

        return result;
    }

    //Вывод последних N транзакций пользователя
    //- **Описание**: Метод возвращает последние N транзакций пользователя.
    //- **Условия**:
    //    - Если транзакций меньше `N`, возвращается их фактическое количество.
    //    - Если транзакций нет или пользователь равен `null`, метод возвращает пустой список.
    public List<Transaction> getLastNTransactions(User user, int n) {
        if(user == null || n <= 0) {
            return List.of();
        }

        return user.getBankAccounts().stream()
                .flatMap(account -> account.getTransactions().stream())
                .sorted(Comparator.comparing(Transaction::getCreatedAt).reversed())
                .limit(n)
                .toList();
    }

    //Вывод топ-N самых больших платежных транзакций пользователя
    //- **Описание** : Метод возвращает `PriorityQueue`, содержащую топ-`N` самых больших транзакций.
    //- **Условия**:
    //    - Учитываются только транзакции типа `PAYMENT`.
    //    - Если транзакций меньше `N`, возвращаются все доступные.
    //    - Если транзакций нет или пользователь равен `null`, метод возвращает пустую очередь.
    //PriorityQueue только в качестве учебного варианта, в данном случае мало уместна и неэффективна
    public PriorityQueue<Transaction> getTopNLargestTransactions(User user, int n) {
        if(user == null || n <= 0) {
            return new PriorityQueue<>();
        }
        return user.getBankAccounts().stream()
                        .flatMap(account -> account.getTransactions().stream())
                        .filter(t -> t.getType() == TransactionType.PAYMENT)
                        .sorted(Comparator.comparing(Transaction::getAmount).reversed())
                        .limit(n)
                        .collect(Collectors.toCollection(() -> new PriorityQueue<>(Comparator.comparing(Transaction::getAmount).reversed())));
    }
}