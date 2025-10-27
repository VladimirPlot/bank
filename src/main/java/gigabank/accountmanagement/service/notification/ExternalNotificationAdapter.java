package gigabank.accountmanagement.service.notification;

import gigabank.accountmanagement.entity.User;

public class ExternalNotificationAdapter implements NotificationService {

    private final ExternalNotificationService external;

    public ExternalNotificationAdapter(ExternalNotificationService external) {
        this.external = external;
    }

    @Override
    public void sendSms(User user, String message) {
        String phone = user != null ? user.getPhoneNumber() : null;
        if (phone != null && !phone.isBlank()) {
            external.sendSms(phone, message);
        }
    }

    @Override
    public void sendEmail(User user, String subject, String body) {
        String email = user != null ? user.getEmail() : null;
        if (email != null && !email.isBlank()) {
            external.sendEmail(email, subject, body);
        }
    }
}