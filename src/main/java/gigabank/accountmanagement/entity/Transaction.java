package gigabank.accountmanagement.entity;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class Transaction {
    private final String id;
    private final BigDecimal amount;
    private final TransactionType type;
    private final String category;
    private final BankAccount bankAccount;
    private final LocalDateTime createdAt;
    private final String merchantName;
    private final String merchantCategoryCode;
    private final String cardNumber;
    private final String bankName;
    private final String digitalWalletId;

    public Transaction(BigDecimal amount, TransactionType type, String category, BankAccount bankAccount,
                       LocalDateTime createdAt, String merchantName, String merchantCategoryCode,
                       String cardNumber, String bankName, String digitalWalletId) {
        this.id = UUID.randomUUID().toString();
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.bankAccount = bankAccount;
        this.createdAt = createdAt;
        this.merchantName = merchantName;
        this.merchantCategoryCode = merchantCategoryCode;
        this.cardNumber = cardNumber;
        this.bankName = bankName;
        this.digitalWalletId = digitalWalletId;
    }

    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public static class TransactionBuilder {
        private BigDecimal amount;
        private TransactionType type;
        private String category;
        private BankAccount bankAccount;
        private LocalDateTime createdAt;
        private String merchantName;
        private String merchantCategoryCode;
        private String cardNumber;
        private String bankName;
        private String digitalWalletId;

        public TransactionBuilder setAmount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public TransactionBuilder setType(TransactionType type) {
            this.type = type;
            return this;
        }

        public TransactionBuilder setCategory(String category) {
            this.category = category;
            return this;
        }

        public TransactionBuilder setBankAccount(BankAccount bankAccount) {
            this.bankAccount = bankAccount;
            return this;
        }

        public TransactionBuilder setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public TransactionBuilder setMerchantName(String merchantName) {
            this.merchantName = merchantName;
            return this;
        }

        public TransactionBuilder setMerchantCategoryCode(String merchantCategoryCode) {
            this.merchantCategoryCode = merchantCategoryCode;
            return this;
        }

        public TransactionBuilder setCardNumber(String cardNumber) {
            this.cardNumber = cardNumber;
            return this;
        }

        public TransactionBuilder setBankName(String bankName) {
            this.bankName = bankName;
            return this;
        }

        public TransactionBuilder setDigitalWalletId(String digitalWalletId) {
            this.digitalWalletId = digitalWalletId;
            return this;
        }

        public Transaction build() {
            if (amount == null) throw new IllegalArgumentException("Сумма не может быть пустой");
            if (type == null) throw new IllegalArgumentException("Тип не может быть пустым");
            if (bankAccount == null) throw new IllegalArgumentException("Банковский аккаунт не может быть пустым");
            if (createdAt == null) createdAt = LocalDateTime.now();

            category = normalizeOrDefault(category, "Разное");
            merchantName = normalizeOrNull(merchantName);
            merchantCategoryCode = normalizeOrNull(merchantCategoryCode);
            cardNumber = normalizeOrNull(cardNumber);
            bankName = normalizeOrNull(bankName);
            digitalWalletId = normalizeOrNull(digitalWalletId);

            amount = amount.setScale(2, RoundingMode.HALF_UP);
            switch (type) {
                case PAYMENT_BY_CARD, PAYMENT_BY_WALLET, WITHDRAWAL, TRANSFER_OUT -> {
                    if (amount.signum() > 0) amount = amount.negate();
                }
                case DEPOSIT, TRANSFER_IN -> {
                    if (amount.signum() < 0) amount = amount.negate();
                }
            }

            if (type == TransactionType.PAYMENT_BY_CARD) {
                if (isBlank(cardNumber))
                    throw new IllegalArgumentException("cardNumber не может быть пустым при оплате картой");
                if (isBlank(merchantName))
                    throw new IllegalArgumentException("merchantName не может быть пустым при оплате картой");
            }
            if (type == TransactionType.PAYMENT_BY_WALLET) {
                if (isBlank(digitalWalletId))
                    throw new IllegalArgumentException("digitalWalletId не может быть пустым при оплате цифровым кошельком");
            }

            return new Transaction(amount, type, category, bankAccount, createdAt,
                    merchantName, merchantCategoryCode, cardNumber, bankName, digitalWalletId);
        }

        private static String normalizeOrNull(String str) {
            if (str == null) return null;
            String normStr = str.trim();
            return normStr.isEmpty() ? null : normStr;
        }

        private static String normalizeOrDefault(String str, String def) {
            if (str == null) return def;
            String normStr = str.trim();
            return normStr.isEmpty() ? def : normStr;
        }

        private static boolean isBlank(String str) {
            return str == null || str.trim().isEmpty();
        }
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", amount=" + amount +
                ", type=" + type +
                ", category='" + category + '\'' +
                ", bankAccount=" + (bankAccount != null ? bankAccount.getAccountNumber() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}