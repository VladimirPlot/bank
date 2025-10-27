package gigabank.accountmanagement.payment;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;

import java.math.BigDecimal;

import java.time.LocalDateTime;
import java.util.Map;

public class CardPaymentStrategy implements PaymentStrategy {
    @Override
    public void process(BankAccount account, BigDecimal amount, Map<String, String> details) {
        if (account == null) throw new IllegalArgumentException("account is null");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");

        String cardNumber = details == null ? null : details.get("cardNumber");
        String merchantName = details == null ? null : details.get("merchantName");
        String merchantCategoryCode = details == null ? null : details.get("merchantCategoryCode");
        String category = details == null ? null : details.get("category");

        if (cardNumber == null || cardNumber.isBlank()) {
            throw new IllegalArgumentException("cardNumber is required");
        }
        if (merchantName == null || merchantName.isBlank()) {
            throw new IllegalArgumentException("merchantName is required");
        }

        Transaction transaction = Transaction.builder()
                .setType(TransactionType.PAYMENT_BY_CARD)
                .setAmount(amount)
                .setBankAccount(account)
                .setCategory(category)
                .setCreatedAt(LocalDateTime.now())
                .setCardNumber(cardNumber)
                .setMerchantName(merchantName)
                .setMerchantCategoryCode(merchantCategoryCode)
                .build();

        account.setBalance(account.getBalance().add(transaction.getAmount()));
        account.getTransactions().add(transaction);
    }
}