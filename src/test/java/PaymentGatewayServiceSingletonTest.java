import gigabank.accountmanagement.service.PaymentGatewayService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

public class PaymentGatewayServiceSingletonTest {

    @Test
    void getInstance_returnsSameObject() {
        PaymentGatewayService first = PaymentGatewayService.getInstance();
        PaymentGatewayService second = PaymentGatewayService.getInstance();
        assertSame(first, second);
    }
}