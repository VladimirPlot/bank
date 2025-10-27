package gigabank.accountmanagement.manager.model;

public enum PaymentMethod {
    CARD, BANK, WALLET;

    public static PaymentMethod fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Payment type is null");
        }
        return PaymentMethod.valueOf(value.trim().toUpperCase());
    }
}