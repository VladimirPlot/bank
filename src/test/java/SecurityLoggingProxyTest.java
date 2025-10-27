import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.security.SecurityLoggingProxy;
import gigabank.accountmanagement.service.bankaccount.BankAccountService;
import gigabank.accountmanagement.service.bankaccount.BankAccountServiceImpl;
import gigabank.accountmanagement.service.notification.NotificationService;
import gigabank.accountmanagement.service.transaction.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SecurityLoggingProxyTest {

    static class NoopNotificationService implements NotificationService {
        @Override
        public void sendSms(User user, String message) {
        }

        @Override
        public void sendEmail(User user, String subject, String body) {
        }
    }

    private BankAccountService delegate;
    private SecurityLoggingProxy proxy;
    private User user;
    private BankAccount account;

    @BeforeEach
    void setup() {
        delegate = new BankAccountServiceImpl(new TransactionService(), new NoopNotificationService());
        proxy = new SecurityLoggingProxy(delegate);

        user = new User("Игорь", null, "Орлов", null, "igor@example.com", "+74444444444");
        account = delegate.createAccount(user, "PX-1");
        delegate.deposit(account, new BigDecimal("500.00"), null);
    }

    private static void setRandom(SecurityLoggingProxy proxy, Random random) throws Exception {
        Field f = SecurityLoggingProxy.class.getDeclaredField("random");
        f.setAccessible(true);
        f.set(proxy, random);
    }

    @Test
    void proxy_allowsOperation_whenAccessGranted() throws Exception {
        setRandom(proxy, new Random() {
            @Override
            public boolean nextBoolean() {
                return true;
            }
        });

        proxy.processCardPayment(account, new BigDecimal("100.00"), "1234", "Shop");
        assertEquals(new BigDecimal("400.00"), account.getBalance());
    }

    @Test
    void proxy_deniesOperation_whenAccessDenied() throws Exception {
        setRandom(proxy, new Random() {
            @Override
            public boolean nextBoolean() {
                return false;
            }
        });

        proxy.processCardPayment(account, new BigDecimal("100.00"), "1234", "Shop");
        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }
}