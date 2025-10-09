package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class BankAccountService {

    private final TransactionService transactionService;

    public BankAccountService(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    public BankAccount createAccount(User user, String accountNumber) {
        Objects.requireNonNull(user, "Пользователь не существует");
        BankAccount bankAccount = new BankAccount(user, accountNumber);
        user.addAccount(bankAccount);
        return bankAccount;
    }

    public void deposit(BankAccount target, BigDecimal amount) {
        validateAmount(amount);
        target.deposit(amount);
        Transaction transaction = transactionService.createTransaction(
                amount, TransactionType.DEPOSIT, "Пополнения", null, target);
        target.addTransaction(transaction);
    }

    public void withdraw(BankAccount source, BigDecimal amount) {
        validateAmount(amount);
        ensureSufficientFunds(source, amount);
        source.withdraw(amount);
        Transaction transaction = transactionService.createTransaction(
                amount, TransactionType.WITHDRAWAL, "Списания", source, null);
        source.addTransaction(transaction);
    }

    public void transfer(BankAccount source, BankAccount target, BigDecimal amount) {
        Objects.requireNonNull(source, "Банковский счёт не существует");
        Objects.requireNonNull(target, "Банковский счёт не существует");
        validateAmount(amount);
        ensureSufficientFunds(source, amount);
        source.withdraw(amount);
        target.deposit(amount);
        Transaction transaction = transactionService.createTransaction(
                amount, TransactionType.TRANSFER, "Переводы", source, target);
        source.addTransaction(transaction);
        target.addTransaction(transaction);

    }

    public void payment(BankAccount source, BigDecimal amount, String category) {
        validateAmount(amount);
        ensureSufficientFunds(source, amount);
        source.withdraw(amount);
        Transaction transaction = transactionService.createTransaction(
                amount, TransactionType.PAYMENT, category, source, null);
        source.addTransaction(transaction);
    }


    public List<Transaction> getTransactionHistory(BankAccount account) {
        Objects.requireNonNull(account, "Банковский счёт не существует");
        return account.getTransactions();
    }

    public BigDecimal getTotalBalance(User user) {
        Objects.requireNonNull(user, "Пользователь не существует");
        return user.getBankAccounts().stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);

    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
    }

    private void ensureSufficientFunds(BankAccount bankAccount, BigDecimal amount) {
        if (bankAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Недостаточно средств");
        }
    }
}