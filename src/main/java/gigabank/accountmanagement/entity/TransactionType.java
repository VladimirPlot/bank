package gigabank.accountmanagement.entity;

import lombok.Getter;

@Getter
public enum TransactionType {
    DEPOSIT, PAYMENT, WITHDRAWAL, TRANSFER_OUT, TRANSFER_IN
}