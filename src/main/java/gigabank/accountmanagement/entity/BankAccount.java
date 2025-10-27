package gigabank.accountmanagement.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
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
}