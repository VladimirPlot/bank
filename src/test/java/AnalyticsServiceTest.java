import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.service.AnalyticsService;
import gigabank.accountmanagement.service.CategoryService;
import gigabank.accountmanagement.service.TransactionService;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AnalyticsServiceTest {

    private CategoryService categoryService;
    private TransactionService transactionService;
    private AnalyticsService analyticsService;

    private User user;
    private BankAccount bankAccount;
    private BankAccount bankAccount1;

    @Before
    public void setUp() {
        categoryService = new CategoryService();
        transactionService = new TransactionService(categoryService);
        analyticsService = new AnalyticsService(categoryService);

        user = new User("Гоша", "Куценко");
        bankAccount = new BankAccount(user, "1111");
        bankAccount1 = new BankAccount(user, "2222");
        user.addAccount(bankAccount);
        user.addAccount(bankAccount1);
    }

    // ---------- ДОП МЕТОДЫ + РЕФЛЕКСИЯ ЧТО БЫ ВЫСТАВЛЯТЬ РАЗНЫЕ ДАТЫ ТРАНЗАКЦИЙ ----------

    //создание транзакции с типом PAYMENT
    private Transaction addPayment(BankAccount source, double amount, String category, LocalDateTime createdAt) {
        Transaction transaction = transactionService.createTransaction(
                BigDecimal.valueOf(amount).setScale(2),
                TransactionType.PAYMENT,
                category,
                source,
                null
        );
        // проставим произвольную дату через reflection
        setFinalField(transaction, "createdAt", createdAt);
        source.addTransaction(transaction);
        return transaction;
    }

    //создание транзакции с типом DEPOSIT
    private Transaction addDeposit(BankAccount target, double amount, LocalDateTime createdAt) {
        Transaction transaction = transactionService.createTransaction(
                BigDecimal.valueOf(amount).setScale(2),
                TransactionType.DEPOSIT,
                "Пополнения",
                null,
                target
        );
        setFinalField(transaction, "createdAt", createdAt);
        target.addTransaction(transaction);
        return transaction;
    }

    private static void setFinalField(Object obj, String fieldName, Object value) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void getMonthlySpendingByCategory_returnsZero_ifAccountNull() {
        BigDecimal sum = analyticsService.getMonthlySpendingByCategory(null, "Продукты");
        assertEquals(BigDecimal.ZERO, sum);
    }

    @Test
    public void getMonthlySpendingByCategory_returnsZero_ifCategoryNotExists() {
        addPayment(bankAccount, 10, "Здоровье", LocalDateTime.now().minusDays(3));
        BigDecimal sum = analyticsService.getMonthlySpendingByCategory(bankAccount, "Продукты");
        assertEquals(BigDecimal.ZERO, sum);
    }

    @Test
    public void getMonthlySpendingByCategoryShouldBeCorrect() {

        categoryService.getOrCreateCategory("Здоровье");

        // за последний месяц
        addPayment(bankAccount, 10.00, "Здоровье", LocalDateTime.now().minusDays(5));
        addPayment(bankAccount, 5.25, "Здоровье", LocalDateTime.now().minusDays(1));

        // другая категория
        addPayment(bankAccount, 100.00, "Такси", LocalDateTime.now().minusDays(2));

        // старше месяца — не считается
        addPayment(bankAccount, 999.00, "Здоровье", LocalDateTime.now().minusMonths(2));

        // не PAYMENT — не считается
        addDeposit(bankAccount, 50.00, LocalDateTime.now().minusDays(3));

        BigDecimal result = analyticsService.getMonthlySpendingByCategory(bankAccount, "Здоровье");
        assertEquals(new BigDecimal("15.25"), result);
    }

    @Test
    public void getMonthlySpendingByCategories_returnsEmpty_ifUserNull() {
        Map<String, BigDecimal> res = analyticsService.getMonthlySpendingByCategories(null, new HashSet<>(Arrays.asList("a", "b")));
        assertTrue(res.isEmpty());
    }

    @Test
    public void getMonthlySpendingByCategories_returnsEmpty_ifNoProvidedCategoriesExist() {
        addPayment(bankAccount, 12.00, "Здоровье", LocalDateTime.now().minusDays(2));
        Set<String> categories = new HashSet<>(Collections.singletonList("Другое"));
        Map<String, BigDecimal> result = analyticsService.getMonthlySpendingByCategories(user, categories);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getMonthlySpendingByCategoriesShouldBeCorrect() {
        // создаём платежи в двух категориях
        addPayment(bankAccount, 10.00, "Здоровье", LocalDateTime.now().minusDays(5));
        addPayment(bankAccount1, 5.00,  "Здоровье", LocalDateTime.now().minusDays(1));
        addPayment(bankAccount, 7.50,  "Такси",     LocalDateTime.now().minusDays(3));

        // старше месяца — не учитывается
        addPayment(bankAccount1, 100.00, "Здоровье", LocalDateTime.now().minusMonths(2));

        // не PAYMENT — не учитывается
        addDeposit(bankAccount, 200.00, LocalDateTime.now().minusDays(4));

        // создаём список категорий
        Set<String> categories = new HashSet<>(Arrays.asList("здоровье", "ТАКСИ", "мелочи"));

        Map<String, BigDecimal> result = analyticsService.getMonthlySpendingByCategories(user, categories);

        assertEquals(2, result.size());
        assertEquals(new BigDecimal("15.00"), result.get("Здоровье"));
        assertEquals(new BigDecimal("7.50"),  result.get("Такси"));
    }

    @Test
    public void getTransactionHistorySortedByAmount_returnsEmpty_ifUserNull() {
        LinkedHashMap<String, List<Transaction>> result = analyticsService.getTransactionHistorySortedByAmount(null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getTransactionHistorySortedByAmountShouldBeCorrect() {
        addPayment(bankAccount, 10.00, "Продукты", LocalDateTime.now().minusDays(1));
        addPayment(bankAccount, 25.00, "Продукты", LocalDateTime.now().minusDays(2));
        addPayment(bankAccount1, 5.00,  "Такси", LocalDateTime.now().minusDays(3));
        addDeposit(bankAccount, 500.00, LocalDateTime.now().minusDays(4)); // игнорируется

        LinkedHashMap<String, List<Transaction>> result = analyticsService.getTransactionHistorySortedByAmount(user);

        assertTrue(result.containsKey("Продукты"));
        assertTrue(result.containsKey("Такси"));

        List<Transaction> food = result.get("Продукты");
        assertEquals(2, food.size());
        // порядок по убыванию BigDecimal
        assertEquals(new BigDecimal("25.00"), food.get(0).getAmount());
        assertEquals(new BigDecimal("10.00"), food.get(1).getAmount());

        List<Transaction> taxi = result.get("Такси");
        assertEquals(1, taxi.size());
        assertEquals(new BigDecimal("5.00"), taxi.get(0).getAmount());
    }

    @Test
    public void getLastNTransactions_returnsEmpty_ifUserNullOrNonPositiveN() {
        assertTrue(analyticsService.getLastNTransactions(null, 5).isEmpty());
        assertTrue(analyticsService.getLastNTransactions(user, 0).isEmpty());
        assertTrue(analyticsService.getLastNTransactions(user, -1).isEmpty());
    }

    @Test
    public void getLastNTransactionsShouldBeCorrect() {
        // создаём даты
        LocalDateTime t1 = LocalDateTime.now().minusDays(5);
        LocalDateTime t2 = LocalDateTime.now().minusDays(3);
        LocalDateTime t3 = LocalDateTime.now().minusDays(2);
        LocalDateTime t4 = LocalDateTime.now().minusDays(1);

        addPayment(bankAccount, 10.00, "A", t1);
        addPayment(bankAccount1, 20.00, "B", t2);
        addPayment(bankAccount, 30.00, "C", t3);
        addPayment(bankAccount1, 40.00, "D", t4);

        List<Transaction> last2 = analyticsService.getLastNTransactions(user, 2);
        assertEquals(2, last2.size());
        assertEquals(t4, last2.get(0).getCreatedAt());
        assertEquals(t3, last2.get(1).getCreatedAt());
    }

    @Test
    public void getTopNLargestTransactions_returnsEmpty_ifUserNullOrNonPositiveN() {
        assertTrue(analyticsService.getTopNLargestTransactions(null, 3).isEmpty());
        assertTrue(analyticsService.getTopNLargestTransactions(user, 0).isEmpty());
    }

    @Test
    public void getTopNLargestTransactionsShouldBeCorrect() {
        addPayment(bankAccount, 5.00,  "X", LocalDateTime.now().minusDays(1));
        addPayment(bankAccount, 12.00, "X", LocalDateTime.now().minusDays(2));
        addPayment(bankAccount1, 7.00,  "Y", LocalDateTime.now().minusDays(3));
        addPayment(bankAccount1, 20.00, "Y", LocalDateTime.now().minusDays(4));
        // не PAYMENT
        addDeposit(bankAccount1, 100.00, LocalDateTime.now().minusDays(1));

        PriorityQueue<Transaction> pq = analyticsService.getTopNLargestTransactions(user, 3);

        assertEquals(3, pq.size());
        assertEquals(new BigDecimal("20.00"), pq.poll().getAmount());
        assertEquals(new BigDecimal("12.00"), pq.poll().getAmount());
        assertEquals(new BigDecimal("7.00"),  pq.poll().getAmount());
    }
}
