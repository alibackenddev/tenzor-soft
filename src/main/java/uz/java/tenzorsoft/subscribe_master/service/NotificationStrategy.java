package uz.java.tenzorsoft.subscribe_master.service;

import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;

public interface NotificationStrategy {

    void send(User recipient, String subject, String message);

    NotificationChannel getChannel();
}
