import gigabank.accountmanagement.aop.ProxyFactory;
import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.service.analytics.AnalyticsService;
import gigabank.accountmanagement.service.analytics.AnalyticsServiceImpl;
import gigabank.accountmanagement.service.category.CategoryService;
import gigabank.accountmanagement.service.transaction.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalyticsServiceTest {

    private CategoryService categoryService;
    private TransactionService transactionService;
    private AnalyticsService analyticsService;

    private User user;
    private BankAccount bankAccount;
    private BankAccount bankAccount1;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService();
        transactionService = new TransactionService();

        AnalyticsServiceImpl real = new AnalyticsServiceImpl(categoryService);
        analyticsService = ProxyFactory.wrap(real);

        user = new User(
                "Гоша",
                null,
                "Куценко",
                null,
                "user@example.com",
                "+70000000000"
        );

        bankAccount = new BankAccount(user, "1111");
        bankAccount1 = new BankAccount(user, "2222");
        user.getBankAccounts().add(bankAccount);
        user.getBankAccounts().add(bankAccount1);
    }

    private Transaction addCardPayment(BankAccount account, double amount, String category, LocalDateTime createdAt) {
        Map<String, String> details = new HashMap<>();
        details.put("category", category);
        details.put("cardNumber", "1234");
        details.put("merchantName", "Some Shop");

        Transaction transaction = transactionService.createTransaction(
                BigDecimal.valueOf(amount),
                TransactionType.PAYMENT_BY_CARD,
                account,
                createdAt,
                details
        );
        account.getTransactions().add(transaction);
        return transaction;
    }

    private Transaction addDeposit(BankAccount account, double amount, LocalDateTime createdAt) {
        Map<String, String> details = new HashMap<>();
        details.put("category", "Пополнения");

        Transaction transaction = transactionService.createTransaction(
                BigDecimal.valueOf(amount),
                TransactionType.DEPOSIT,
                account,
                createdAt,
                details
        );
        account.getTransactions().add(transaction);
        return transaction;
    }

    @Test
    void getMonthlySpendingByCategory_returnsZero_ifAccountNull() {
        BigDecimal sum = analyticsService.getMonthlySpendingByCategory(null, "Продукты");
        assertEquals(BigDecimal.ZERO, sum);
    }

    @Test
    void getMonthlySpendingByCategory_returnsZero_ifCategoryNotExists() {
        addCardPayment(bankAccount, 10, "Здоровье", LocalDateTime.now().minusDays(3));
        BigDecimal sum = analyticsService.getMonthlySpendingByCategory(bankAccount, "Несуществующая");
        assertEquals(BigDecimal.ZERO, sum);
    }

    @Test
    void getMonthlySpendingByCategoryShouldBeCorrect() {
        addCardPayment(bankAccount, 10.00, "Здоровье", LocalDateTime.now().minusDays(5));
        addCardPayment(bankAccount, 5.25, "Здоровье", LocalDateTime.now().minusDays(1));

        addCardPayment(bankAccount, 100.00, "Такси", LocalDateTime.now().minusDays(2));

        addCardPayment(bankAccount, 999.00, "Здоровье", LocalDateTime.now().minusMonths(2));

        addDeposit(bankAccount, 50.00, LocalDateTime.now().minusDays(3));

        BigDecimal result = analyticsService.getMonthlySpendingByCategory(bankAccount, "Здоровье");
        assertEquals(new BigDecimal("15.25"), result);
    }

    @Test
    void getMonthlySpendingByCategories_returnsEmpty_ifUserNull() {
        Map<String, BigDecimal> result = analyticsService.getMonthlySpendingByCategories(null, Set.of("a", "b"));
        assertTrue(result.isEmpty());
    }

    @Test
    void getMonthlySpendingByCategories_returnsEmpty_ifNoProvidedCategoriesExist() {
        addCardPayment(bankAccount, 12.00, "Здоровье", LocalDateTime.now().minusDays(2));
        Map<String, BigDecimal> result = analyticsService.getMonthlySpendingByCategories(user, Set.of("Другое"));
        assertTrue(result.isEmpty());
    }

    @Test
    void getMonthlySpendingByCategoriesShouldBeCorrect() {
        addCardPayment(bankAccount, 10.00, "Здоровье", LocalDateTime.now().minusDays(5));
        addCardPayment(bankAccount1, 5.00, "Здоровье", LocalDateTime.now().minusDays(1));
        addCardPayment(bankAccount, 7.50, "Такси", LocalDateTime.now().minusDays(3));

        addCardPayment(bankAccount1, 100.00, "Здоровье", LocalDateTime.now().minusMonths(2));

        addDeposit(bankAccount, 200.00, LocalDateTime.now().minusDays(4));

        Set<String> categories = new HashSet<>(Arrays.asList("здоровье", "ТАКСИ", "мелочи"));

        Map<String, BigDecimal> result = analyticsService.getMonthlySpendingByCategories(user, categories);

        assertEquals(2, result.size());
        assertEquals(new BigDecimal("15.00"), result.get("Здоровье"));
        assertEquals(new BigDecimal("7.50"), result.get("Такси"));
    }

    @Test
    void getTransactionHistorySortedByAmount_returnsEmpty_ifUserNull() {
        LinkedHashMap<String, List<Transaction>> result = analyticsService.getTransactionHistorySortedByAmount(null);
        assertTrue(result.isEmpty());
    }

    @Test
    void getTransactionHistorySortedByAmountShouldBeCorrect() {
        addCardPayment(bankAccount, 10.00, "Продукты", LocalDateTime.now().minusDays(1));
        addCardPayment(bankAccount, 25.00, "Продукты", LocalDateTime.now().minusDays(2));
        addCardPayment(bankAccount1, 5.00, "Такси", LocalDateTime.now().minusDays(3));
        addDeposit(bankAccount, 500.00, LocalDateTime.now().minusDays(4));

        LinkedHashMap<String, List<Transaction>> result = analyticsService.getTransactionHistorySortedByAmount(user);

        assertTrue(result.containsKey("Продукты"));
        assertTrue(result.containsKey("Такси"));

        List<Transaction> food = result.get("Продукты");
        assertEquals(2, food.size());
        assertEquals(new BigDecimal("25.00"), food.get(0).getAmount().abs());
        assertEquals(new BigDecimal("10.00"), food.get(1).getAmount().abs());

        List<Transaction> taxi = result.get("Такси");
        assertEquals(1, taxi.size());
        assertEquals(new BigDecimal("5.00"), taxi.get(0).getAmount().abs());
    }

    @Test
    void getLastNTransactions_returnsEmpty_ifUserNullOrNonPositiveN() {
        assertTrue(analyticsService.getLastNTransactions(null, 5).isEmpty());
        assertTrue(analyticsService.getLastNTransactions(user, 0).isEmpty());
        assertTrue(analyticsService.getLastNTransactions(user, -1).isEmpty());
    }

    @Test
    void getLastNTransactionsShouldBeCorrect() {
        LocalDateTime t1 = LocalDateTime.now().minusDays(5);
        LocalDateTime t2 = LocalDateTime.now().minusDays(3);
        LocalDateTime t3 = LocalDateTime.now().minusDays(2);
        LocalDateTime t4 = LocalDateTime.now().minusDays(1);

        addCardPayment(bankAccount, 10.00, "Продукты", t1);
        addCardPayment(bankAccount1, 20.00, "Такси", t2);
        addCardPayment(bankAccount, 30.00, "Кафе и рестораны", t3);
        addCardPayment(bankAccount1, 40.00, "Здоровье", t4);

        List<Transaction> last2 = analyticsService.getLastNTransactions(user, 2);
        assertEquals(2, last2.size());
        assertEquals(t4, last2.get(0).getCreatedAt());
        assertEquals(t3, last2.get(1).getCreatedAt());
    }

    @Test
    void getTopNLargestTransactions_returnsEmpty_ifUserNullOrNonPositiveN() {
        assertTrue(analyticsService.getTopNLargestTransactions(null, 3).isEmpty());
        assertTrue(analyticsService.getTopNLargestTransactions(user, 0).isEmpty());
    }

    @Test
    void getTopNLargestTransactionsShouldBeCorrect() {
        addCardPayment(bankAccount, 5.00, "Продукты", LocalDateTime.now().minusDays(1));
        addCardPayment(bankAccount, 12.00, "Здоровье", LocalDateTime.now().minusDays(2));
        addCardPayment(bankAccount1, 7.00, "Такси", LocalDateTime.now().minusDays(3));
        addCardPayment(bankAccount1, 20.00, "Кафе и рестораны", LocalDateTime.now().minusDays(4));
        addDeposit(bankAccount1, 100.00, LocalDateTime.now().minusDays(1));

        PriorityQueue<Transaction> pq = analyticsService.getTopNLargestTransactions(user, 3);

        assertEquals(3, pq.size());
        assertEquals(new BigDecimal("20.00"), pq.poll().getAmount().abs());
        assertEquals(new BigDecimal("12.00"), pq.poll().getAmount().abs());
        assertEquals(new BigDecimal("7.00"), pq.poll().getAmount().abs());
    }

    @Test
    void analyze_performance() {
        transactionService.createTransaction(
                new BigDecimal("100.00"), TransactionType.PAYMENT_BY_CARD, bankAccount,
                LocalDateTime.now(), Map.of("category", "Такси", "cardNumber", "1234", "merchantName", "A")
        );
        transactionService.createTransaction(
                new BigDecimal("50.00"), TransactionType.PAYMENT_BY_CARD, bankAccount,
                LocalDateTime.now().minusDays(10), Map.of("category", "Здоровье", "cardNumber", "1234", "merchantName", "B")
        );
        transactionService.createTransaction(
                new BigDecimal("200.00"), TransactionType.PAYMENT_BY_CARD, bankAccount1,
                LocalDateTime.now().minusMonths(1), Map.of("category", "Такси", "cardNumber", "1234", "merchantName", "C")
        );
        transactionService.createTransaction(
                new BigDecimal("150.00"), TransactionType.PAYMENT_BY_CARD, bankAccount1,
                LocalDateTime.now().minusDays(5), Map.of("category", "Продукты", "cardNumber", "1234", "merchantName", "D")
        );

        bankAccount.getTransactions().addAll(
                bankAccount.getTransactions().isEmpty()
                        ? List.of(
                        transactionService.createTransaction(new BigDecimal("100.00"), TransactionType.PAYMENT_BY_CARD, bankAccount, LocalDateTime.now(), Map.of("category", "Такси", "cardNumber", "1234", "merchantName", "A")),
                        transactionService.createTransaction(new BigDecimal("50.00"), TransactionType.PAYMENT_BY_CARD, bankAccount, LocalDateTime.now().minusDays(10), Map.of("category", "Здоровье", "cardNumber", "1234", "merchantName", "B"))
                )
                        : List.of()
        );
        bankAccount1.getTransactions().addAll(
                bankAccount1.getTransactions().isEmpty()
                        ? List.of(
                        transactionService.createTransaction(new BigDecimal("200.00"), TransactionType.PAYMENT_BY_CARD, bankAccount1, LocalDateTime.now().minusMonths(1), Map.of("category", "Такси", "cardNumber", "1234", "merchantName", "C")),
                        transactionService.createTransaction(new BigDecimal("150.00"), TransactionType.PAYMENT_BY_CARD, bankAccount1, LocalDateTime.now().minusDays(5), Map.of("category", "Продукты", "cardNumber", "1234", "merchantName", "D"))
                )
                        : List.of()
        );

        List<Transaction> transactions = user.getBankAccounts().stream()
                .flatMap(acc -> acc.getTransactions().stream())
                .collect(Collectors.toList());

        long start = System.currentTimeMillis();
        transactions.stream()
                .filter(t -> t.getType() == TransactionType.PAYMENT_BY_CARD || t.getType() == TransactionType.PAYMENT_BY_WALLET)
                .filter(t -> t.getAmount().abs().compareTo(new BigDecimal("1000")) > 0)
                .sorted(Comparator.comparing(Transaction::getAmount))
                .count();
        long seq = System.currentTimeMillis() - start;

        start = System.currentTimeMillis();
        transactions.parallelStream()
                .filter(t -> t.getType() == TransactionType.PAYMENT_BY_CARD || t.getType() == TransactionType.PAYMENT_BY_WALLET)
                .filter(t -> t.getAmount().abs().compareTo(new BigDecimal("1000")) > 0)
                .sorted(Comparator.comparing(Transaction::getAmount))
                .count();
        long par = System.currentTimeMillis() - start;

        System.out.println("Sequential stream time: " + seq + " ms");
        System.out.println("Parallel stream time: " + par + " ms");
    }
}
