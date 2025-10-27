package gigabank.accountmanagement.service.notification;

import gigabank.accountmanagement.entity.User;

public interface NotificationService {
    void sendSms(User user, String message);

    void sendEmail(User user, String subject, String body);
}
