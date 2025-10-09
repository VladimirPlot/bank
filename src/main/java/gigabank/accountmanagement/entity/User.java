package gigabank.accountmanagement.entity;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class User {
    private final String id;
    private String firstName;
    private String lastName;
    private final LocalDateTime createdAt;
    private final List<BankAccount> bankAccounts;

    public User(String firstName, String lastName) {
        this.id = UUID.randomUUID().toString();
        this.firstName = firstName;
        this.lastName = lastName;
        this.createdAt = LocalDateTime.now();
        this.bankAccounts = new ArrayList<>();
    }

    public void addAccount(BankAccount bankAccount) {
        bankAccounts.add(bankAccount);
    }

    public BankAccount getBankAccountByName(String accountNumber) {
        for (BankAccount account : bankAccounts) {
            if(accountNumber.equalsIgnoreCase(account.getAccountNumber())) {
                return account;
            }
        }
        return null;
    }
}
