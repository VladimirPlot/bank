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
    private final BankAccount sourceAccount;
    private final BankAccount targetAccount;
    private final LocalDateTime createdAt;

    public Transaction(BigDecimal amount, TransactionType type, String category, BankAccount sourceAccount, BankAccount targetAccount) {
        this.id = UUID.randomUUID().toString();
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.sourceAccount = sourceAccount;
        this.targetAccount = targetAccount;
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", amount=" + amount +
                ", type=" + type +
                ", category='" + category + '\'' +
                ", source=" + (sourceAccount != null ? sourceAccount.getAccountNumber() : null) +
                ", target=" + (targetAccount != null ? targetAccount.getAccountNumber() : null) +
                ", createdAt=" + createdAt +
                '}';
    }
}
