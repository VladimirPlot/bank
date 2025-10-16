package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class BankAccountService {

    private final TransactionService transactionService;
    private final CategoryService categoryService;

    public BankAccountService(TransactionService transactionService, CategoryService categoryService) {
        this.transactionService = transactionService;
        this.categoryService = categoryService;
    }

    public BankAccount createAccount(User user, String accountNumber) {
        Objects.requireNonNull(user, "Пользователь не существует");

        BankAccount bankAccount = new BankAccount(user, accountNumber);
        user.getBankAccounts().add(bankAccount);
        return bankAccount;
    }

    public void deposit(BankAccount bankAccount, BigDecimal amount) {
        requirePositiveAmount(amount);

        BigDecimal a = normalizeAmount(amount);
        bankAccount.setBalance(bankAccount.getBalance().add(a));
        Transaction transaction = transactionService.createTransaction(
                a, TransactionType.DEPOSIT, "Пополнения", bankAccount, LocalDateTime.now());
        bankAccount.getTransactions().add(transaction);
    }

    public void withdraw(BankAccount bankAccount, BigDecimal amount) {
        requirePositiveAmount(amount);
        ensureSufficientFunds(bankAccount, amount);

        BigDecimal a = normalizeAmount(amount).negate();
        bankAccount.setBalance(bankAccount.getBalance().add(a));
        Transaction transaction = transactionService.createTransaction(
                a, TransactionType.WITHDRAWAL, "Списания", bankAccount, LocalDateTime.now());
        bankAccount.getTransactions().add(transaction);
    }

    public void transfer(BankAccount source, BankAccount target, BigDecimal amount) {
        Objects.requireNonNull(source, "Банковский счёт не существует");
        Objects.requireNonNull(target, "Банковский счёт не существует");
        requirePositiveAmount(amount);
        ensureSufficientFunds(source, amount);

        BigDecimal a = normalizeAmount(amount);
        source.setBalance(source.getBalance().add(a.negate()));
        target.setBalance(target.getBalance().add(a));

        Transaction transactionTransferOut = transactionService.createTransaction(
                a.negate(), TransactionType.TRANSFER_OUT, "Переводы", source, LocalDateTime.now());
        Transaction transactionTransferIn = transactionService.createTransaction(
                a, TransactionType.TRANSFER_IN, "Переводы", target, LocalDateTime.now());

        source.getTransactions().add(transactionTransferOut);
        target.getTransactions().add(transactionTransferIn);
    }

    public void payment(BankAccount bankAccount, BigDecimal amount, String category) {
        requirePositiveAmount(amount);
        ensureSufficientFunds(bankAccount, amount);
        categoryService.requireValidName(category);
        if (!categoryService.checkCategory(category)) {
            throw new IllegalArgumentException("Неизвестная категория: " + category);
        }

        BigDecimal a = normalizeAmount(amount).negate();

        bankAccount.setBalance(bankAccount.getBalance().add(a));
        Transaction transaction = transactionService.createTransaction(
                a, TransactionType.PAYMENT, category, bankAccount, LocalDateTime.now());
        bankAccount.getTransactions().add(transaction);
    }

    public List<Transaction> getTransactionHistory(BankAccount bankAccount) {
        Objects.requireNonNull(bankAccount, "Банковский счёт не существует");
        return bankAccount.getTransactions();
    }

    public BigDecimal getTotalBalance(User user) {
        Objects.requireNonNull(user, "Пользователь не существует");
        return user.getBankAccounts().stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    private void ensureSufficientFunds(BankAccount bankAccount, BigDecimal amount) {
        if (bankAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Недостаточно средств");
        }
    }

    private static void requirePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
    }

    private static BigDecimal normalizeAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}