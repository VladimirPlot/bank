package gigabank.accountmanagement.service;

import java.math.BigDecimal;

//Внешняя платежная система
public class PaymentGatewayService {
    private static PaymentGatewayService instance;

    public static synchronized PaymentGatewayService getInstance() {
        if (instance == null) {
            instance = new PaymentGatewayService();
        }
        return instance;
    }

    private PaymentGatewayService() {
        System.out.println("Создано новое подключение к платёжной системе...");
    }

    public boolean authorize(String transactionId, BigDecimal amount) {
        //Здесь эмуляция вызова внешней платежной системы
        System.out.println("Авторизация транзакции " + transactionId + " на сумму " + amount);
        return true;
    }

    public boolean refund(String transactionId, BigDecimal amount) {
        //Здесь эмуляция вызова внешней платежной системы
        System.out.println("Осуществление возврата " + transactionId + " на сумму " + amount);
        return true;
    }
}