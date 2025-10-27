package gigabank.accountmanagement.security;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.payment.PaymentStrategy;
import gigabank.accountmanagement.service.bankaccount.BankAccountService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class SecurityLoggingProxy implements BankAccountService {
    private final BankAccountService bankAccountService;
    private final Random random = new Random();

    public SecurityLoggingProxy(BankAccountService bankAccountService) {
        this.bankAccountService = Objects.requireNonNull(bankAccountService, "delegate is null");
    }

    @Override
    public BankAccount createAccount(User user, String accountNumber) {
        return bankAccountService.createAccount(user, accountNumber);
    }

    @Override
    public void deposit(BankAccount bankAccount, BigDecimal amount, Map<String, String> details) {
        bankAccountService.deposit(bankAccount, amount, details);
    }

    @Override
    public void withdraw(BankAccount bankAccount, BigDecimal amount, Map<String, String> details) {
        bankAccountService.withdraw(bankAccount, amount, details);
    }

    @Override
    public void transfer(BankAccount source, BankAccount target, BigDecimal amount) {
        bankAccountService.transfer(source, target, amount);
    }

    @Override
    public List<Transaction> getTransactionHistory(BankAccount bankAccount) {
        return bankAccountService.getTransactionHistory(bankAccount);
    }

    @Override
    public BigDecimal getTotalBalance(User user) {
        return bankAccountService.getTotalBalance(user);
    }

    @Override
    public void processPayment(BankAccount bankAccount, BigDecimal amount, PaymentStrategy strategy, Map<String, String> details) {
        bankAccountService.processPayment(bankAccount, amount, strategy, details);
    }

    @Override
    public void processCardPayment(BankAccount bankAccount, BigDecimal amount, String cardNumber, String merchantName) {
        System.out.println("Проверка доступа для выполнения операции...");
        if (random.nextBoolean()) {
            System.out.println("Доступ разрешён. Выполняем операцию...");
            bankAccountService.processCardPayment(bankAccount, amount, cardNumber, merchantName);
        } else {
            System.out.println("Доступ запрещён. Операция отменена.");
        }
    }

    @Override
    public void processBankTransfer(BankAccount bankAccount, BigDecimal amount, String bankName) {
        System.out.println("Проверка доступа для выполнения операции...");
        if (random.nextBoolean()) {
            System.out.println("Доступ разрешён. Выполняем операцию...");
            bankAccountService.processBankTransfer(bankAccount, amount, bankName);
        } else {
            System.out.println("Доступ запрещён. Операция отменена.");
        }
    }

    @Override
    public void processWalletPayment(BankAccount bankAccount, BigDecimal amount, String walletId) {
        System.out.println("Проверка доступа для выполнения операции...");
        if (random.nextBoolean()) {
            System.out.println("Доступ разрешён. Выполняем операцию...");
            bankAccountService.processWalletPayment(bankAccount, amount, walletId);
        } else {
            System.out.println("Доступ запрещён. Операция отменена.");
        }
    }
}
