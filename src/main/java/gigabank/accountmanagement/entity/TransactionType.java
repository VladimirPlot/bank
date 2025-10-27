package gigabank.accountmanagement.entity;

import lombok.Getter;

@Getter
public enum TransactionType {
    DEPOSIT, PAYMENT_BY_CARD, PAYMENT_BY_WALLET, WITHDRAWAL, TRANSFER_OUT, TRANSFER_IN
}