package gigabank.accountmanagement.entity;

import lombok.Getter;

import java.math.BigDecimal;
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

    public Transaction(BigDecimal amount, TransactionType type, String category, BankAccount bankAccount, LocalDateTime createdAt) {
        this.id = UUID.randomUUID().toString();
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.bankAccount = bankAccount;
        this.createdAt = createdAt;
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