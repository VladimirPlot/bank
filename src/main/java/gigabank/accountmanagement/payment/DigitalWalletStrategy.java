package gigabank.accountmanagement.payment;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class DigitalWalletStrategy implements PaymentStrategy {
    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        if (account == null) throw new IllegalArgumentException("account is null");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");

        String walletId = details == null ? null : details.get("digitalWalletId");
        String merchantName = details == null ? null : details.get("merchantName");
        String category = details == null ? null : details.get("category");

        if (walletId == null || walletId.isBlank()) {
            throw new IllegalArgumentException("digitalWalletId is required");
        }

        Transaction transaction = Transaction.builder()
                .setType(TransactionType.PAYMENT_BY_WALLET)
                .setAmount(amount)
                .setBankAccount(account)
                .setCategory(category)
                .setCreatedAt(LocalDateTime.now())
                .setMerchantName(merchantName)
                .setDigitalWalletId(walletId)
                .build();

        account.setBalance(account.getBalance().add(transaction.getAmount()));
        account.getTransactions().add(transaction);
    }
}