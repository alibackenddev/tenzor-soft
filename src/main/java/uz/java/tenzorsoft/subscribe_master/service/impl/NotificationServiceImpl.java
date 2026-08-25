package uz.java.tenzorsoft.subscribe_master.service.impl;


import org.springframework.stereotype.Service;
import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;
import uz.java.tenzorsoft.subscribe_master.exceptions.CustomNotFoundException;
import uz.java.tenzorsoft.subscribe_master.service.NotificationService;
import uz.java.tenzorsoft.subscribe_master.service.NotificationStrategy;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final Map<NotificationChannel, NotificationStrategy> strategies;

    public NotificationServiceImpl(List<NotificationStrategy> notificationStrategies) {
        this.strategies = notificationStrategies.stream()
                .collect(Collectors.toMap(
                        NotificationStrategy::getChannel,
                        Function.identity()
                ));
    }

    @Override
    public void notify(NotificationChannel channel, User recipient, String subject, String message) {
        NotificationStrategy strategy = strategies.get(channel);

        if (strategy == null) {
            throw new CustomNotFoundException("Bu kanal uchun strategiya topilmadi: " + channel);
        }
        strategy.send(recipient, subject, message);
    }
}
