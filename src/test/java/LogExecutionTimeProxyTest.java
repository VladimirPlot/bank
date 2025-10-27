import gigabank.accountmanagement.annotation.LogExecutionTime;
import gigabank.accountmanagement.aop.ProxyFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LogExecutionTimeProxyTest {

    interface DemoService {
        String greet(String name);

        int add(int a, int b);
    }

    static class DemoServiceImpl implements DemoService {
        @Override
        @LogExecutionTime
        public String greet(String name) {
            return "Hello, " + name;
        }

        @Override
        public int add(int a, int b) {
            return a + b;
        }
    }

    @Test
    void annotatedMethod_executesWithoutErrors_andBehaviorIsSame() {
        DemoServiceImpl real = new DemoServiceImpl();
        DemoService proxy = ProxyFactory.wrap(real);

        String realResult = real.greet("World");
        String proxyResult = proxy.greet("World");

        assertEquals(realResult, proxyResult);
        assertEquals(5, proxy.add(2, 3));
    }
}