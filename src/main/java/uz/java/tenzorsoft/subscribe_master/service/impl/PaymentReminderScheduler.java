package uz.java.tenzorsoft.subscribe_master.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;
import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;
import uz.java.tenzorsoft.subscribe_master.repository.UserRepository;
import uz.java.tenzorsoft.subscribe_master.service.NotificationService;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentReminderScheduler {

    private final SubscriptionServiceImpl subscriptionServiceImpl;
    private static final int REMINDER_DAYS_BEFORE = 2;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Tashkent")
    @Transactional(readOnly = true)
    public void checkPayments() {

        List<Subscription> subscriptions = subscriptionServiceImpl
                .findExpiringInTwoDays();

        for (Subscription subscription : subscriptions) {
            sendReminderSafely(subscription);
        }
    }

    private void sendReminderSafely(Subscription subscription) {
        try {
            Optional<User> userOpt = userRepository.findById(subscription.getUser().getId());

            if (userOpt.isEmpty()) {
                log.warn("Obuna id={} uchun foydalanuvchi topilmadi (userId={})",
                        subscription.getId(), subscription.getUser().getId());
                return;
            }

            User user = userOpt.get();
            NotificationChannel channel = user.getPreferredChannel();

            String subject = "To'lov muddati yaqinlashmoqda: " + subscription.getName();
            String message = "\"%s\" obunangiz uchun to'lov %d kundan keyin (%s) amalga oshiriladi. Summasi: %s %s"
                    .formatted(
                            subscription.getName(),
                            REMINDER_DAYS_BEFORE,
                            subscription.getNextPaymentDate(),
                            subscription.getPrice(),
                            subscription.getCurrency()
                    );

            notificationService.notify(channel, user, subject, message);

        } catch (Exception e) {
            // Xatolikni yutib yubormaymiz — logga yozamiz, lekin cycle davom etadi.
            log.error("Obuna id={} uchun ogohlantirish yuborishda xatolik: {}",
                    subscription.getId(), e.getMessage(), e);
        }
    }
}
