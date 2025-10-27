import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.service.bankaccount.BankAccountServiceImpl;
import gigabank.accountmanagement.service.notification.NotificationService;
import gigabank.accountmanagement.service.transaction.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class BankAccountServiceTest {

    static class TestNotificationService implements NotificationService {
        int smsCount = 0;
        int emailCount = 0;

        @Override
        public void sendSms(User user, String message) {
            smsCount++;
        }

        @Override
        public void sendEmail(User user, String subject, String body) {
            emailCount++;
        }
    }

    private User primaryUser;
    private User secondaryUser;

    private TransactionService transactionService;
    private TestNotificationService notificationService;
    private BankAccountServiceImpl bankAccountService;

    @BeforeEach
    void setUp() {
        primaryUser = new User(
                "Имя",
                null,
                "Фамилия",
                null,
                "primary@example.com",
                "+70000000001"
        );
        secondaryUser = new User(
                "Паша",
                null,
                "Пачуфаров",
                null,
                "secondary@example.com",
                "+70000000002"
        );

        transactionService = new TransactionService();
        notificationService = new TestNotificationService();
        bankAccountService = new BankAccountServiceImpl(transactionService, notificationService);
    }

    @Test
    void accountShouldBeCreated() {
        BankAccount bankAccount = bankAccountService.createAccount(primaryUser, "1222");
        assertEquals("1222", bankAccount.getAccountNumber());
        assertTrue(primaryUser.getBankAccounts().contains(bankAccount));
    }

    @Test
    void depositShouldBeCredited() {
        BankAccount bankAccount = bankAccountService.createAccount(primaryUser, "1333");
        bankAccountService.deposit(bankAccount, new BigDecimal("500.00"), null);

        assertEquals(new BigDecimal("500.00"), bankAccount.getBalance());
        assertEquals(1, notificationService.smsCount);
        assertEquals(1, notificationService.emailCount);
    }

    @Test
    void withdrawShouldBeCompleted() {
        BankAccount bankAccount = bankAccountService.createAccount(primaryUser, "1444");
        bankAccountService.deposit(bankAccount, new BigDecimal("500.00"), null);

        bankAccountService.withdraw(bankAccount, new BigDecimal("300.00"), null);

        assertEquals(new BigDecimal("200.00"), bankAccount.getBalance());
        assertEquals(2, notificationService.smsCount);
        assertEquals(2, notificationService.emailCount);
    }

    @Test
    void transferShouldBeCompleted() {
        BankAccount sourceAccount = bankAccountService.createAccount(primaryUser, "1111");
        BankAccount targetAccount = bankAccountService.createAccount(secondaryUser, "1112");

        bankAccountService.deposit(sourceAccount, new BigDecimal("1000.00"), null);
        assertEquals(new BigDecimal("1000.00"), sourceAccount.getBalance());

        bankAccountService.transfer(sourceAccount, targetAccount, new BigDecimal("333.00"));

        assertEquals(new BigDecimal("667.00"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("333.00"), targetAccount.getBalance());

        assertEquals(3, notificationService.smsCount);
        assertEquals(3, notificationService.emailCount);
    }

    @Test
    void cardAndWalletPaymentsShouldBeCompleted() {
        BankAccount bankAccount = bankAccountService.createAccount(primaryUser, "1555");

        bankAccountService.deposit(bankAccount, new BigDecimal("1000.00"), null);

        bankAccountService.processCardPayment(
                bankAccount,
                new BigDecimal("300.00"),
                "1234",
                "Магазин"
        );

        bankAccountService.processWalletPayment(
                bankAccount,
                new BigDecimal("350.00"),
                "WALLET-XYZ"
        );

        assertEquals(new BigDecimal("350.00"), bankAccount.getBalance());

        assertEquals(3, notificationService.smsCount);
        assertEquals(3, notificationService.emailCount);
    }

    @Test
    void transactionHistoryShouldBeSaved() {
        BankAccount bankAccount = bankAccountService.createAccount(primaryUser, "1666");

        bankAccountService.deposit(bankAccount, new BigDecimal("1000.00"), null);
        bankAccountService.withdraw(bankAccount, new BigDecimal("200.00"), null);

        Map<String, String> cardDetails = new HashMap<>();
        cardDetails.put("cardNumber", "9999");
        cardDetails.put("merchantName", "Продуктовый");

        bankAccountService.processCardPayment(
                bankAccount,
                new BigDecimal("100.00"),
                cardDetails.get("cardNumber"),
                cardDetails.get("merchantName")
        );

        assertEquals(3, bankAccountService.getTransactionHistory(bankAccount).size());
    }

    @Test
    void totalBalanceShouldBeCorrect() {
        BankAccount firstAccount = bankAccountService.createAccount(primaryUser, "1777");
        BankAccount secondAccount = bankAccountService.createAccount(primaryUser, "1778");
        BankAccount thirdAccount = bankAccountService.createAccount(primaryUser, "1779");

        bankAccountService.deposit(firstAccount, new BigDecimal("1000.00"), null);
        bankAccountService.deposit(secondAccount, new BigDecimal("333.00"), null);
        bankAccountService.deposit(thirdAccount, new BigDecimal("222.00"), null);

        assertEquals(new BigDecimal("1555.00"), bankAccountService.getTotalBalance(primaryUser));
    }

    @Test
    void totalBalanceShouldThrowExceptionOnNullUser() {
        assertThrows(NullPointerException.class, () -> bankAccountService.getTotalBalance(null));
    }
}