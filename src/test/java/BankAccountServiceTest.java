import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.service.BankAccountService;
import gigabank.accountmanagement.service.CategoryService;
import gigabank.accountmanagement.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BankAccountServiceTest {

    private User user;
    private User user2;

    private CategoryService categoryService;
    private TransactionService transactionService;
    private BankAccountService bankAccountService;

    @BeforeEach
    public void setup() {
        user = new User("Имя", "Фамилия");
        user2 = new User("Паша", "Пачуфаров");

        categoryService = new CategoryService();
        transactionService = new TransactionService(categoryService);
        bankAccountService = new BankAccountService(transactionService, categoryService);
    }

    @Test
    public void accountShouldBeCreated() {
        BankAccount bankAccount = bankAccountService.createAccount(user, "1222");
        assertEquals("1222", bankAccount.getAccountNumber());
    }

    @Test
    public void depositShouldBeCredited() {
        BankAccount bankAccount = bankAccountService.createAccount(user, "1333");
        bankAccountService.deposit(bankAccount, new BigDecimal("500.00"));
        assertEquals(new BigDecimal("500.00"), bankAccount.getBalance());
    }

    @Test
    public void withdrawShouldBeCompleted() {
        BankAccount bankAccount = bankAccountService.createAccount(user, "1444");
        bankAccountService.deposit(bankAccount, new BigDecimal("500.00"));
        assertEquals(new BigDecimal("500.00"), bankAccount.getBalance());

        bankAccountService.withdraw(bankAccount, new BigDecimal("300.00"));
        assertEquals(new BigDecimal("200.00"), bankAccount.getBalance());
    }

    @Test
    public void transferShouldBeCompleted() {
        BankAccount bankAccountUser1 = bankAccountService.createAccount(user, "1111");
        BankAccount bankAccountUser2 = bankAccountService.createAccount(user2, "1112");
        bankAccountService.deposit(bankAccountUser1, new BigDecimal("1000.00"));
        assertEquals(new BigDecimal("1000.00"), bankAccountUser1.getBalance());

        bankAccountService.transfer(bankAccountUser1, bankAccountUser2, new BigDecimal("333.00"));

        assertEquals(new BigDecimal("667.00"), bankAccountUser1.getBalance());
        assertEquals(new BigDecimal("333.00"), bankAccountUser2.getBalance());
    }

    @Test
    public void paymentShouldBeCompleted() {
        BankAccount bankAccount = bankAccountService.createAccount(user, "1555");
        bankAccountService.deposit(bankAccount, new BigDecimal("1000.00"));
        bankAccountService.payment(bankAccount, new BigDecimal("300.00"), "Продукты");
        bankAccountService.payment(bankAccount, new BigDecimal("350.00"), "Здоровье");
        assertEquals(new BigDecimal("350.00"), bankAccount.getBalance());
    }

    @Test
    public void transactionHistoryShouldBeSaved() {
        BankAccount bankAccount = bankAccountService.createAccount(user, "1666");
        bankAccountService.deposit(bankAccount, new BigDecimal("1000.00"));
        bankAccountService.withdraw(bankAccount, new BigDecimal("200.00"));
        bankAccountService.payment(bankAccount, new BigDecimal("100.00"), "Продукты");

        assertEquals(3, bankAccountService.getTransactionHistory(bankAccount).size());
    }

    @Test
    public void totalBalanceShouldBeCorrect() {
        BankAccount bankAccount = bankAccountService.createAccount(user, "1777");
        BankAccount bankAccount1 = bankAccountService.createAccount(user, "1778");
        BankAccount bankAccount2 = bankAccountService.createAccount(user, "1779");
        bankAccountService.deposit(bankAccount, new BigDecimal("1000.00"));
        bankAccountService.deposit(bankAccount1, new BigDecimal("333.00"));
        bankAccountService.deposit(bankAccount2, new BigDecimal("222.00"));
        assertEquals(new BigDecimal("1555.00"), bankAccountService.getTotalBalance(user));
    }

    @Test
    void totalBalanceShouldThrowException() {
        assertThrows(NullPointerException.class, () -> bankAccountService.getTotalBalance(null));
    }

}
