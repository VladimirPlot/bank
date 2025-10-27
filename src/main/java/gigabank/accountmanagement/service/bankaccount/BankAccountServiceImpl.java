package gigabank.accountmanagement.service.bankaccount;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.payment.BankTransferStrategy;
import gigabank.accountmanagement.payment.CardPaymentStrategy;
import gigabank.accountmanagement.payment.DigitalWalletStrategy;
import gigabank.accountmanagement.payment.PaymentStrategy;
import gigabank.accountmanagement.service.PaymentGatewayService;
import gigabank.accountmanagement.service.notification.NotificationService;
import gigabank.accountmanagement.service.transaction.TransactionService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class BankAccountServiceImpl implements BankAccountService {

    private final TransactionService transactionService;
    private final PaymentGatewayService paymentGatewayService;
    private final NotificationService notificationService;

    private final PaymentStrategy cardPaymentStrategy = new CardPaymentStrategy();
    private final PaymentStrategy bankTransferStrategy = new BankTransferStrategy();
    private final PaymentStrategy digitalWalletStrategy = new DigitalWalletStrategy();

    public BankAccountServiceImpl(TransactionService transactionService, NotificationService notificationService) {
        this.transactionService = Objects.requireNonNull(transactionService, "transactionService is null");
        this.notificationService = Objects.requireNonNull(notificationService, "notificationService is null");
        this.paymentGatewayService = PaymentGatewayService.getInstance();
    }

    @Override
    public BankAccount createAccount(User user, String accountNumber) {
        Objects.requireNonNull(user, "Пользователь не существует");

        BankAccount bankAccount = new BankAccount(user, accountNumber);
        user.getBankAccounts().add(bankAccount);
        return bankAccount;
    }

    @Override
    public void deposit(BankAccount bankAccount, BigDecimal amount, Map<String, String> details) {
        Objects.requireNonNull(bankAccount, "Банковский счёт не существует");
        requirePositiveAmount(amount);

        BigDecimal normalizedAmount = normalizeAmount(amount);
        bankAccount.setBalance(bankAccount.getBalance().add(normalizedAmount));

        Map<String, String> detailsWithCategory = (details == null) ? Map.of() : details;
        if (!detailsWithCategory.containsKey("category")) {
            Map<String, String> mutable = new HashMap<>(detailsWithCategory);
            mutable.put("category", "Пополнения");
            detailsWithCategory = mutable;
        }

        Transaction transaction = transactionService.createTransaction(
                normalizedAmount, TransactionType.DEPOSIT, bankAccount, LocalDateTime.now(), detailsWithCategory);
        bankAccount.getTransactions().add(transaction);

        notificationService.sendSms(bankAccount.getOwner(),
                "Пополнение счёта " + bankAccount.getAccountNumber() + " на " + normalizedAmount);
        notificationService.sendEmail(bankAccount.getOwner(),
                "Пополнение счёта", "На счёт " + bankAccount.getAccountNumber() + " зачислено " + normalizedAmount + ".");
    }

    @Override
    public void withdraw(BankAccount bankAccount, BigDecimal amount, Map<String, String> details) {
        Objects.requireNonNull(bankAccount, "Банковский счёт не существует");
        requirePositiveAmount(amount);
        ensureSufficientFunds(bankAccount, amount);

        BigDecimal negativeAmount = normalizeAmount(amount).negate();
        bankAccount.setBalance(bankAccount.getBalance().add(negativeAmount));

        Map<String, String> detailsWithCategory = (details == null) ? Map.of() : details;
        if (!detailsWithCategory.containsKey("category")) {
            Map<String, String> mutable = new HashMap<>(detailsWithCategory);
            mutable.put("category", "Списания");
            detailsWithCategory = mutable;
        }

        Transaction transaction = transactionService.createTransaction(
                negativeAmount, TransactionType.WITHDRAWAL, bankAccount, LocalDateTime.now(), detailsWithCategory);
        bankAccount.getTransactions().add(transaction);

        notificationService.sendSms(bankAccount.getOwner(),
                "Снятие со счёта " + bankAccount.getAccountNumber() + " на " + negativeAmount.abs());
        notificationService.sendEmail(bankAccount.getOwner(),
                "Снятие со счёта", "Со счёта " + bankAccount.getAccountNumber() + " списано " + negativeAmount.abs() + ".");
    }

    @Override
    public void transfer(BankAccount source, BankAccount target, BigDecimal amount) {
        Objects.requireNonNull(source, "Банковский счёт (источник) не существует");
        Objects.requireNonNull(target, "Банковский счёт (получатель) не существует");
        requirePositiveAmount(amount);
        ensureSufficientFunds(source, amount);

        BigDecimal normalizedAmount = normalizeAmount(amount);

        source.setBalance(source.getBalance().add(normalizedAmount.negate()));
        target.setBalance(target.getBalance().add(normalizedAmount));

        Map<String, String> transferDetails = Map.of("category", "Переводы");

        Transaction transactionTransferOut = transactionService.createTransaction(
                normalizedAmount.negate(), TransactionType.TRANSFER_OUT, source, LocalDateTime.now(), transferDetails);

        Transaction transactionTransferIn = transactionService.createTransaction(
                normalizedAmount, TransactionType.TRANSFER_IN, target, LocalDateTime.now(), transferDetails);

        source.getTransactions().add(transactionTransferOut);
        target.getTransactions().add(transactionTransferIn);

        notificationService.sendSms(source.getOwner(),
                "Перевод со счёта " + source.getAccountNumber() + " на " + normalizedAmount
                        + " получателю " + target.getAccountNumber());
        notificationService.sendEmail(source.getOwner(),
                "Перевод выполнен", "Со счёта " + source.getAccountNumber() + " переведено " + normalizedAmount
                        + " на счёт " + target.getAccountNumber() + ".");

        notificationService.sendSms(target.getOwner(),
                "Зачисление на счёт " + target.getAccountNumber() + " суммы " + normalizedAmount);
        notificationService.sendEmail(target.getOwner(),
                "Зачисление средств", "На счёт " + target.getAccountNumber() + " зачислено " + normalizedAmount
                        + " от " + source.getAccountNumber() + ".");
    }

    @Override
    public List<Transaction> getTransactionHistory(BankAccount bankAccount) {
        Objects.requireNonNull(bankAccount, "Банковский счёт не существует");
        return bankAccount.getTransactions();
    }

    @Override
    public BigDecimal getTotalBalance(User user) {
        Objects.requireNonNull(user, "Пользователь не существует");
        return user.getBankAccounts().stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public void processPayment(BankAccount bankAccount,
                               BigDecimal amount,
                               PaymentStrategy strategy,
                               Map<String, String> details) {
        Objects.requireNonNull(bankAccount, "Банковский счёт не существует");
        Objects.requireNonNull(strategy, "Платёжная стратегия не существует");
        requirePositiveAmount(amount);
        ensureSufficientFunds(bankAccount, amount);

        String authorizationId = "PAY-" + bankAccount.getAccountNumber() + "-" + System.currentTimeMillis();
        paymentGatewayService.authorize(authorizationId, normalizeAmount(amount));

        strategy.process(bankAccount, amount, details);
        notificationService.sendSms(bankAccount.getOwner(),
                "Платёж со счёта " + bankAccount.getAccountNumber() + " на " + normalizeAmount(amount) + " выполнен.");
        notificationService.sendEmail(bankAccount.getOwner(),
                "Платёж выполнен", "Платёж на сумму " + normalizeAmount(amount) + " успешно выполнен со счёта "
                        + bankAccount.getAccountNumber() + ".");
    }

    @Override
    public void processCardPayment(BankAccount bankAccount,
                                   BigDecimal amount,
                                   String cardNumber,
                                   String merchantName) {
        Map<String, String> details = new HashMap<>();
        details.put("cardNumber", cardNumber);
        details.put("merchantName", merchantName);
        processPayment(bankAccount, amount, cardPaymentStrategy, details);
    }

    @Override
    public void processBankTransfer(BankAccount bankAccount,
                                    BigDecimal amount,
                                    String bankName) {
        Map<String, String> details = new HashMap<>();
        details.put("bankName", bankName);
        processPayment(bankAccount, amount, bankTransferStrategy, details);
    }

    @Override
    public void processWalletPayment(BankAccount bankAccount,
                                     BigDecimal amount,
                                     String walletId) {
        Map<String, String> details = new HashMap<>();
        details.put("digitalWalletId", walletId);
        processPayment(bankAccount, amount, digitalWalletStrategy, details);
    }

    private void ensureSufficientFunds(BankAccount bankAccount, BigDecimal amount) {
        BigDecimal normalized = normalizeAmount(amount);
        if (bankAccount.getBalance().compareTo(normalized) < 0) {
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