package gigabank.accountmanagement.service.bankaccount;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.payment.PaymentStrategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface BankAccountService {
    BankAccount createAccount(User user, String accountNumber);

    void deposit(BankAccount bankAccount, BigDecimal amount, Map<String, String> details);

    void withdraw(BankAccount bankAccount, BigDecimal amount, Map<String, String> details);

    void transfer(BankAccount source, BankAccount target, BigDecimal amount);

    List<Transaction> getTransactionHistory(BankAccount bankAccount);

    BigDecimal getTotalBalance(User user);

    void processPayment(BankAccount bankAccount,
                        BigDecimal amount,
                        PaymentStrategy strategy,
                        Map<String, String> details);

    void processCardPayment(BankAccount bankAccount,
                            BigDecimal amount,
                            String cardNumber,
                            String merchantName);

    void processBankTransfer(BankAccount bankAccount,
                             BigDecimal amount,
                             String bankName);

    void processWalletPayment(BankAccount bankAccount,
                              BigDecimal amount,
                              String walletId);
}