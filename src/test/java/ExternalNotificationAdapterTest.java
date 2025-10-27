import gigabank.accountmanagement.entity.User;
import gigabank.accountmanagement.service.notification.ExternalNotificationAdapter;
import gigabank.accountmanagement.service.notification.ExternalNotificationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExternalNotificationAdapterTest {

    static class CountingExternalNotificationService extends ExternalNotificationService {
        int smsCount = 0;
        int emailCount = 0;
        String lastPhone = null;
        String lastEmail = null;
        String lastSmsMessage = null;
        String lastEmailSubject = null;
        String lastEmailBody = null;

        @Override
        public void sendSms(String phone, String msg) {
            smsCount++;
            lastPhone = phone;
            lastSmsMessage = msg;
        }

        @Override
        public void sendEmail(String email, String subject, String body) {
            emailCount++;
            lastEmail = email;
            lastEmailSubject = subject;
            lastEmailBody = body;
        }
    }

    @Test
    void adapter_sendsSmsAndEmail_usingUserFields() {
        CountingExternalNotificationService external = new CountingExternalNotificationService();
        ExternalNotificationAdapter adapter = new ExternalNotificationAdapter(external);

        User user = new User("Мария", null, "Котова", null, "maria@example.com", "+75555555555");

        adapter.sendSms(user, "Здравствуйте!");
        adapter.sendEmail(user, "Тема", "Текст");

        assertEquals(1, external.smsCount);
        assertEquals(1, external.emailCount);
        assertEquals("+75555555555", external.lastPhone);
        assertEquals("Здравствуйте!", external.lastSmsMessage);
        assertEquals("maria@example.com", external.lastEmail);
        assertEquals("Тема", external.lastEmailSubject);
        assertEquals("Текст", external.lastEmailBody);
    }
}