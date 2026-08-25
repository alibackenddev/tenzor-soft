package uz.java.tenzorsoft.subscribe_master.service.impl;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;
import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;
import uz.java.tenzorsoft.subscribe_master.exceptions.GenericRuntimeException;
import uz.java.tenzorsoft.subscribe_master.service.NotificationStrategy;

@Service
@RequiredArgsConstructor
public class EmailNotifier implements NotificationStrategy {

    private final JavaMailSender mailSender;

    @Override
    public void send( User user, String subject, String message) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            mimeMessage.setFrom(new InternetAddress("tenzor_soft@gmail.com"));
            mimeMessage.setRecipient(Message.RecipientType.TO, new InternetAddress(user.getEmail()));
            mimeMessage.setSubject(subject);
            mimeMessage.setText(message);
            mailSender.send(mimeMessage);
        } catch (MessagingException me) {
            throw new GenericRuntimeException(me.getMessage());
        }
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.EMAIL;
    }
}
