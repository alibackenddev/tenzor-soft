package uz.java.tenzorsoft.subscribe_master.service;


import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;

public interface NotificationService {

    /**
     * Berilgan kanal orqali xabar yuboradi.
     */
    void notify(NotificationChannel channel, User recipient, String subject, String message);
}
