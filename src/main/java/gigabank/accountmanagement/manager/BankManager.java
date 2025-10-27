package gigabank.accountmanagement.manager;

import gigabank.accountmanagement.dto.UserRequest;
import gigabank.accountmanagement.entity.BankAccount;
import gigabank.accountmanagement.manager.model.PaymentMethod;
import gigabank.accountmanagement.manager.port.BankAccountFinder;
import gigabank.accountmanagement.service.bankaccount.BankAccountService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class BankManager {

    private final BankAccountService bankAccountService;
    private final BankAccountFinder bankAccountFinder;

    public BankManager(BankAccountService bankAccountService,
                       BankAccountFinder bankAccountFinder) {
        this.bankAccountService = Objects.requireNonNull(bankAccountService, "bankAccountService is null");
        this.bankAccountFinder = Objects.requireNonNull(bankAccountFinder, "bankAccountFinder is null");
    }

    public void processRequests(List<UserRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return;
        }

        for (UserRequest request : requests) {
            if (request == null) continue;

            BankAccount account = bankAccountFinder.findById(request.getAccountId());
            if (account == null) {
                System.out.println("Account not found: " + request.getAccountId());
                continue;
            }

            BigDecimal amount = request.getAmount();
            Map<String, String> details = request.getPaymentDetails();
            PaymentMethod method;

            try {
                method = PaymentMethod.fromString(request.getPaymentType());
            } catch (IllegalArgumentException ex) {
                System.out.println("Unsupported payment type: " + request.getPaymentType());
                continue;
            }

            switch (method) {
                case CARD -> {
                    String cardNumber = get(details, "cardNumber");
                    String merchantName = get(details, "merchantName");
                    bankAccountService.processCardPayment(account, amount, cardNumber, merchantName);
                    System.out.println("Card payment processed for account " + account.getAccountNumber());
                }
                case BANK -> {
                    String bankName = get(details, "bankName");
                    bankAccountService.processBankTransfer(account, amount, bankName);
                    System.out.println("Bank transfer processed for account " + account.getAccountNumber());
                }
                case WALLET -> {
                    String walletId = get(details, "digitalWalletId");
                    bankAccountService.processWalletPayment(account, amount, walletId);
                    System.out.println("Wallet payment processed for account " + account.getAccountNumber());
                }
            }
        }
    }

    private static String get(Map<String, String> map, String key) {
        return map == null ? null : map.get(key);
    }
}