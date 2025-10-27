package gigabank.accountmanagement.manager.port;

import gigabank.accountmanagement.entity.BankAccount;

public interface BankAccountFinder {
    BankAccount findById(int accountId);
}