package uz.java.tenzorsoft.subscribe_master.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;
import uz.java.tenzorsoft.subscribe_master.service.NotificationStrategy;

@Component
public class LogNotifier implements NotificationStrategy {

    private static final Logger log = LoggerFactory.getLogger(LogNotifier.class);

    @Override
    public void send(User recipient, String subject, String message) {
        log.info("[NOTIFICATION - LOG] Qabul qiluvchi: {} | Mavzu: {} | Xabar: {}",
                recipient.getUsername(), subject, message);
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.LOG;
    }
}
