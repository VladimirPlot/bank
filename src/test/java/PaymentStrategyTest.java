import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.payment.BankTransferStrategy;
import gigabank.accountmanagement.payment.CardPaymentStrategy;
import gigabank.accountmanagement.payment.DigitalWalletStrategy;
import gigabank.accountmanagement.payment.PaymentStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PaymentStrategyTest {

    private User user;
    private BankAccount account;

    @BeforeEach
    void init() {
        user = new User("Анна", null, "Смирнова", null, "anna@example.com", "+73333333333");
        account = new BankAccount(user, "PS-1");
        account.setBalance(new BigDecimal("1000.00"));
    }

    @Test
    void cardPayment_reducesBalance() {
        PaymentStrategy strategy = new CardPaymentStrategy();
        Map<String, String> details = new HashMap<>();
        details.put("cardNumber", "9999");
        details.put("merchantName", "Shop");
        details.put("category", "Продукты");

        strategy.process(account, new BigDecimal("120.00"), details);

        assertEquals(new BigDecimal("880.00"), account.getBalance());
    }

    @Test
    void bankTransfer_reducesBalance() {
        PaymentStrategy strategy = new BankTransferStrategy();
        Map<String, String> details = new HashMap<>();
        details.put("bankName", "DemoBank");
        details.put("category", "Переводы");

        strategy.process(account, new BigDecimal("300.00"), details);

        assertEquals(new BigDecimal("700.00"), account.getBalance());
    }

    @Test
    void digitalWallet_reducesBalance() {
        PaymentStrategy strategy = new DigitalWalletStrategy();
        Map<String, String> details = new HashMap<>();
        details.put("digitalWalletId", "W-1");
        details.put("merchantName", "Service");
        details.put("category", "Подписки");

        strategy.process(account, new BigDecimal("250.00"), details);

        assertEquals(new BigDecimal("750.00"), account.getBalance());
    }
}