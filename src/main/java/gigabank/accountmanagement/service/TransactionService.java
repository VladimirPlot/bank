package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionService {

    private final CategoryService categoryService;

    public TransactionService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public Transaction createTransaction(BigDecimal amount,
                                         TransactionType type,
                                         String category,
                                         BankAccount bankAccount,
                                         LocalDateTime localDateTime) {

        categoryService.requireValidName(category);
        if (type == TransactionType.PAYMENT && !categoryService.checkCategory(category)) {
            throw new IllegalArgumentException("Неизвестная категория: " + category);
        }
        return new Transaction(amount, type, category, bankAccount, localDateTime);
    }
}