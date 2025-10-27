package gigabank.accountmanagement.service.analytics;

import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.entity.Transaction;
import gigabank.accountmanagement.entity.User;

import java.math.BigDecimal;
import java.util.*;

public interface AnalyticsService {
    BigDecimal getMonthlySpendingByCategory(BankAccount bankAccount, String category);

    Map<String, BigDecimal> getMonthlySpendingByCategories(User user, Set<String> categories);

    LinkedHashMap<String, List<Transaction>> getTransactionHistorySortedByAmount(User user);

    List<Transaction> getLastNTransactions(User user, int n);

    PriorityQueue<Transaction> getTopNLargestTransactions(User user, int n);
}
