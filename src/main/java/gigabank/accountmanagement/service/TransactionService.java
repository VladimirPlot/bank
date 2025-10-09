package gigabank.accountmanagement.service;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;

import java.math.BigDecimal;

public class TransactionService {

    private final CategoryService categoryService;

    public TransactionService(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public Transaction createTransaction(BigDecimal amount,
                                         TransactionType type,
                                         String category,
                                         BankAccount source,
                                         BankAccount target) {

        categoryService.getOrCreateCategory(category);
        return new Transaction(amount, type, category, source, target);
    }
}