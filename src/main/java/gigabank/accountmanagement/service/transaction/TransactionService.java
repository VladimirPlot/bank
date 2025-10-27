package gigabank.accountmanagement.service.transaction;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.TransactionType;
import gigabank.accountmanagement.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.*;

public class TransactionService {

    public Transaction createTransaction(BigDecimal amount,
                                         TransactionType type,
                                         BankAccount bankAccount,
                                         LocalDateTime createdAt,
                                         Map<String, String> details) {
        LocalDateTime localDateTime = (createdAt != null) ? createdAt : LocalDateTime.now();
        return new Transaction.TransactionBuilder()
                .setAmount(amount)
                .setType(type)
                .setCategory(get(details, "category"))
                .setBankAccount(bankAccount)
                .setCreatedAt(localDateTime)
                .setMerchantName(get(details, "merchantName"))
                .setMerchantCategoryCode(get(details, "merchantCategoryCode"))
                .setCardNumber(get(details, "cardNumber"))
                .setBankName(get(details, "bankName"))
                .setDigitalWalletId(get(details, "digitalWalletId"))
                .build();
    }

    private static String get(Map<String, String> map, String key) {
        if (map == null) return null;
        return map.get(key);
    }

    public List<Transaction> filterTransactions(User user, Predicate<Transaction> predicate) {
        if (user == null) {
            return Collections.emptyList();
        }
        return user.getBankAccounts().stream()
                .flatMap(bankAccount -> bankAccount.getTransactions().stream())
                .filter(predicate)
                .toList();
    }

    public List<String> transformTransactions(User user, Function<Transaction, String> function) {
        if (user == null) {
            return Collections.emptyList();
        }
        return user.getBankAccounts().stream()
                .flatMap(bankAccount -> bankAccount.getTransactions().stream())
                .map(function)
                .toList();
    }

    public void processTransactions(User user, Consumer<Transaction> consumer) {
        if (user == null) return;
        user.getBankAccounts().stream()
                .flatMap(bankAccount -> bankAccount.getTransactions().stream())
                .forEach(consumer);
    }

    public List<Transaction> createTransactionList(Supplier<List<Transaction>> supplier) {
        return supplier.get();
    }

    public List<Transaction> mergeTransactionLists(List<Transaction> list1,
                                                   List<Transaction> list2,
                                                   BiFunction<List<Transaction>, List<Transaction>, List<Transaction>> biFunction) {
        return biFunction.apply(list1, list2);
    }
}