import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.service.transaction.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TransactionServiceTest {

    private TransactionService transactionService;
    private User user;
    private BankAccount firstAccount;
    private BankAccount secondAccount;

    @BeforeEach
    public void setUp() {
        transactionService = new TransactionService();

        user = new User(
                "Геннадий",
                null,
                "Букин",
                null,
                "gena@example.com",
                "+79990000000"
        );
        firstAccount = new BankAccount(user, "1111");
        secondAccount = new BankAccount(user, "2222");
        user.getBankAccounts().add(firstAccount);
        user.getBankAccounts().add(secondAccount);

        addCardPayment(firstAccount, "100.00", "Такси", LocalDateTime.now());
        addCardPayment(firstAccount, "50.00", "Здоровье", LocalDateTime.now().minusDays(10));
        addWalletPayment(secondAccount, "200.00", "Такси", LocalDateTime.now().minusMonths(1));
        addWalletPayment(secondAccount, "150.00", "Продукты", LocalDateTime.now().minusDays(5));
    }

    private Transaction addCardPayment(BankAccount account, String amount,
                                       String category, LocalDateTime createdAt) {
        Map<String, String> details = new HashMap<>();
        details.put("category", category);
        details.put("cardNumber", "1111");
        details.put("merchantName", "DemoShop");
        details.put("merchantCategoryCode", "5999");
        Transaction tx = transactionService.createTransaction(
                new BigDecimal(amount),
                TransactionType.PAYMENT_BY_CARD,
                account,
                createdAt,
                details
        );
        account.getTransactions().add(tx);
        return tx;
    }

    private Transaction addWalletPayment(BankAccount account, String amount,
                                         String category, LocalDateTime createdAt) {
        Map<String, String> details = new HashMap<>();
        details.put("category", category);
        details.put("digitalWalletId", "WALLET-123");
        details.put("merchantName", "DemoService");
        Transaction tx = transactionService.createTransaction(
                new BigDecimal(amount),
                TransactionType.PAYMENT_BY_WALLET,
                account,
                createdAt,
                details
        );
        account.getTransactions().add(tx);
        return tx;
    }

    @Test
    public void filterTransactions_filtersByPaymentTypes() {
        Predicate<Transaction> isPayment =
                transaction -> transaction.getType() == TransactionType.PAYMENT_BY_CARD
                        || transaction.getType() == TransactionType.PAYMENT_BY_WALLET;

        List<Transaction> filtered = transactionService.filterTransactions(user, isPayment);
        assertEquals(4, filtered.size());

        Predicate<Transaction> isLargePayment =
                transaction -> transaction.getAmount().abs().compareTo(new BigDecimal("100.00")) > 0;

        List<Transaction> large = transactionService.filterTransactions(user, isLargePayment);
        assertEquals(2, large.size());
    }

    @Test
    public void filterTransactions_returnsEmpty_onNullUser() {
        Predicate<Transaction> isPayment =
                transaction -> transaction.getType() == TransactionType.PAYMENT_BY_CARD
                        || transaction.getType() == TransactionType.PAYMENT_BY_WALLET;

        List<Transaction> filtered = transactionService.filterTransactions(null, isPayment);
        assertTrue(filtered.isEmpty());
    }

    @Test
    public void transformTransactions_mapsToStringAmountsAbs() {
        Function<Transaction, String> toAmountStringAbs =
                transaction -> transaction.getAmount().abs().toString();

        List<String> stringAmounts = transactionService.transformTransactions(user, toAmountStringAbs);
        assertEquals(4, stringAmounts.size());
        assertTrue(stringAmounts.contains("100.00"));
        assertTrue(stringAmounts.contains("50.00"));
        assertTrue(stringAmounts.contains("200.00"));
        assertTrue(stringAmounts.contains("150.00"));
    }

    @Test
    public void transformTransactions_returnsEmpty_onNullUser() {
        Function<Transaction, String> toReadable =
                transaction -> transaction.getId() + ": " + transaction.getAmount().abs();
        List<String> result = transactionService.transformTransactions(null, toReadable);
        assertTrue(result.isEmpty());
    }

    @Test
    public void processTransactions_appliesConsumer() {
        List<String> processedIds = new ArrayList<>();
        Consumer<Transaction> collectIds = transaction -> processedIds.add(transaction.getId());
        transactionService.processTransactions(user, collectIds);
        assertEquals(4, processedIds.size());
    }

    @Test
    public void processTransactions_doesNothing_onNullUser() {
        List<String> processedIds = new ArrayList<>();
        Consumer<Transaction> collectIds = transaction -> processedIds.add(transaction.getId());
        transactionService.processTransactions(null, collectIds);
        assertTrue(processedIds.isEmpty());
    }

    @Test
    public void createTransactionList_usesSupplier() {
        Supplier<List<Transaction>> supplier = () -> {
            Map<String, String> details1 = Map.of(
                    "category", "Категория1",
                    "cardNumber", "2222",
                    "merchantName", "Shop1"
            );
            Map<String, String> details2 = Map.of(
                    "category", "Категория2",
                    "digitalWalletId", "W-2",
                    "merchantName", "Service2"
            );
            Transaction t1 = transactionService.createTransaction(
                    new BigDecimal("300.00"),
                    TransactionType.PAYMENT_BY_CARD,
                    firstAccount,
                    LocalDateTime.now(),
                    details1
            );
            Transaction t2 = transactionService.createTransaction(
                    new BigDecimal("400.00"),
                    TransactionType.PAYMENT_BY_WALLET,
                    firstAccount,
                    LocalDateTime.now(),
                    details2
            );
            return List.of(t1, t2);
        };

        List<Transaction> created = transactionService.createTransactionList(supplier);
        assertEquals(2, created.size());
        assertEquals(new BigDecimal("300.00"), created.get(0).getAmount().abs());
        assertEquals(new BigDecimal("400.00"), created.get(1).getAmount().abs());
    }
}