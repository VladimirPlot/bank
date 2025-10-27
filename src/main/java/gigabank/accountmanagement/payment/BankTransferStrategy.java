package gigabank.accountmanagement.payment;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class BankTransferStrategy implements PaymentStrategy {
    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        if (account == null) throw new IllegalArgumentException("account is null");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");

        String bankName = details == null ? null : details.get("bankName");
        if (bankName == null || bankName.isBlank()) {
            throw new IllegalArgumentException("bankName is required");
        }

        Transaction transaction = Transaction.builder()
                .setType(TransactionType.TRANSFER_OUT)
                .setAmount(amount)
                .setBankAccount(account)
                .setCategory(details != null ? details.getOrDefault("category", "Переводы") : "Переводы")
                .setCreatedAt(LocalDateTime.now())
                .setBankName(bankName)
                .build();

        account.setBalance(account.getBalance().add(transaction.getAmount()));
        account.getTransactions().add(transaction);
    }
}