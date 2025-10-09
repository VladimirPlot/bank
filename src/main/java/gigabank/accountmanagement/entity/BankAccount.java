package gigabank.accountmanagement.entity;

import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@ToString
public class BankAccount {
    private final String id;
    private final String accountNumber;
    private BigDecimal balance;
    private final User owner;
    private final List<Transaction> transactions;

    public BankAccount(User owner, String accountNumber) {
        this.id = UUID.randomUUID().toString();
        this.accountNumber = accountNumber;
        this.balance = BigDecimal.ZERO.setScale(2);
        this.owner = owner;
        this.transactions = new ArrayList<>();
    }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public boolean isEnoughBalance(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }
}
