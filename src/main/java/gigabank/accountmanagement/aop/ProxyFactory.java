package gigabank.accountmanagement.aop;

import java.lang.reflect.Proxy;

public class ProxyFactory {
    private ProxyFactory() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T wrap(T target) {
        Class<?> targetClass = target.getClass();
        Class<?>[] interfaces = targetClass.getInterfaces();
        if (interfaces.length == 0) {
            throw new IllegalArgumentException(
                    "JDK-прокси требуют хотя бы один интерфейс. " +
                            "Класс " + targetClass.getName() + " не реализует интерфейсы."
            );
        }

        return (T) Proxy.newProxyInstance(
                targetClass.getClassLoader(),
                interfaces,
                new LoggingInvocationHandler(target)
        );
    }
}