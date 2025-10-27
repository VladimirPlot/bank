import gigabank.accountmanagement.entity.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionBuilderTest {

    @Test
    void buildWithMandatoryFields_only() {
        User user = new User("Иван", null, "Иванов", null, "ivan@example.com", "+70000000000");
        BankAccount account = new BankAccount(user, "ACC-1");

        Transaction transaction = Transaction.builder()
                .setAmount(new BigDecimal("100.00"))
                .setType(TransactionType.DEPOSIT)
                .setBankAccount(account)
                .setCreatedAt(LocalDateTime.now())
                .build();

        assertNotNull(transaction.getId());
        assertEquals(new BigDecimal("100.00"), transaction.getAmount());
        assertEquals(TransactionType.DEPOSIT, transaction.getType());
        assertEquals("Разное", transaction.getCategory());
        assertSame(account, transaction.getBankAccount());


        assertNull(transaction.getMerchantName());
        assertNull(transaction.getMerchantCategoryCode());
        assertNull(transaction.getCardNumber());
        assertNull(transaction.getBankName());
        assertNull(transaction.getDigitalWalletId());
    }

    @Test
    void buildWithAllFields_cardPayment() {
        User user = new User("Павел", null, "Петров", null, "pavel@example.com", "+71111111111");
        BankAccount account = new BankAccount(user, "ACC-2");

        Transaction transaction = Transaction.builder()
                .setAmount(new BigDecimal("350.00"))
                .setType(TransactionType.PAYMENT_BY_CARD)
                .setCategory("Продукты")
                .setBankAccount(account)
                .setCreatedAt(LocalDateTime.now())
                .setMerchantName("DemoShop")
                .setMerchantCategoryCode("5411")
                .setCardNumber("1234")
                .setBankName("DemoBank")
                .setDigitalWalletId("WAL-XYZ")
                .build();

        assertEquals(TransactionType.PAYMENT_BY_CARD, transaction.getType());
        assertEquals("Продукты", transaction.getCategory());
        assertEquals(new BigDecimal("350.00"), transaction.getAmount().abs());
        assertEquals("DemoShop", transaction.getMerchantName());
        assertEquals("5411", transaction.getMerchantCategoryCode());
        assertEquals("1234", transaction.getCardNumber());
        assertEquals("DemoBank", transaction.getBankName());
        assertEquals("WAL-XYZ", transaction.getDigitalWalletId());
    }

    @Test
    void missingOptionalFields_areNull() {
        User user = new User("Олег", null, "Сидоров", null, "oleg@example.com", "+72222222222");
        BankAccount account = new BankAccount(user, "ACC-3");

        Transaction transaction = Transaction.builder()
                .setAmount(new BigDecimal("200.00"))
                .setType(TransactionType.TRANSFER_IN)
                .setBankAccount(account)
                .setCreatedAt(LocalDateTime.now())
                .build();

        assertNull(transaction.getMerchantName());
        assertNull(transaction.getMerchantCategoryCode());
        assertNull(transaction.getCardNumber());
        assertNull(transaction.getDigitalWalletId());
    }
}