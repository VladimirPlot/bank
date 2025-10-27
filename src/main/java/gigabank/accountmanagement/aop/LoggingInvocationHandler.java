package gigabank.accountmanagement.aop;

import gigabank.accountmanagement.annotation.LogExecutionTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class LoggingInvocationHandler implements InvocationHandler {

    private static final Logger log = LoggerFactory.getLogger(LoggingInvocationHandler.class);

    private final Object target;

    public LoggingInvocationHandler(Object target) {
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method interfaceMethod, Object[] args) throws Throwable {
        Method implMethod = target.getClass().getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());
        boolean annotated = implMethod.isAnnotationPresent(LogExecutionTime.class);

        long startNs = 0;
        if (annotated) {
            log.info("→ [{}] start", signature(implMethod));
            startNs = System.nanoTime();
        }

        try {
            if (!implMethod.canAccess(target)) {
                implMethod.setAccessible(true);
            }
            return implMethod.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getTargetException();
        } finally {
            if (annotated) {
                long tookMs = (System.nanoTime() - startNs) / 1_000_000;
                log.info("← [{}] end ({} ms)", signature(implMethod), tookMs);
            }
        }
    }

    private String signature(Method m) {
        return m.getDeclaringClass().getSimpleName() + "." + m.getName();
    }
}