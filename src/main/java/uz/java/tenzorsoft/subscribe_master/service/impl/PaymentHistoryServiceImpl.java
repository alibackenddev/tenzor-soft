package uz.java.tenzorsoft.subscribe_master.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.java.tenzorsoft.subscribe_master.dto.CurrencyInfoResponse;
import uz.java.tenzorsoft.subscribe_master.dto.PaymentHistoryResponse;
import uz.java.tenzorsoft.subscribe_master.entity.PaymentHistory;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;
import uz.java.tenzorsoft.subscribe_master.exceptions.CustomNotFoundException;
import uz.java.tenzorsoft.subscribe_master.exceptions.ValidationException;
import uz.java.tenzorsoft.subscribe_master.mapper.PaymentHistoryMapper;
import uz.java.tenzorsoft.subscribe_master.repository.PaymentHistoryRepository;
import uz.java.tenzorsoft.subscribe_master.repository.SubscriptionRepository;
import uz.java.tenzorsoft.subscribe_master.service.CurrencyService;
import uz.java.tenzorsoft.subscribe_master.service.PaymentHistoryService;
import uz.java.tenzorsoft.subscribe_master.util.SessionUser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PaymentHistoryServiceImpl implements PaymentHistoryService {

    private final PaymentHistoryRepository paymentHistoryRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PaymentHistoryMapper paymentHistoryMapper;
    private final CurrencyService currencyService;

    public PaymentHistoryServiceImpl(PaymentHistoryRepository paymentHistoryRepository,
                                     SubscriptionRepository subscriptionRepository,
                                     PaymentHistoryMapper paymentHistoryMapper, CurrencyService currencyService) {
        this.paymentHistoryRepository = paymentHistoryRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.paymentHistoryMapper = paymentHistoryMapper;
        this.currencyService = currencyService;
    }

    @Override
    @Transactional
    public PaymentHistoryResponse recordPayment(Subscription subscription) {
        CurrencyInfoResponse currencyNow = currencyService.getCurrency(LocalDate.now());
        PaymentHistory history = new PaymentHistory(
                subscription,
                subscription.getPrice(),
                subscription.getCurrency(),
                LocalDateTime.now(),
                subscription.getNextPaymentDate(),
                subscription.getPrice().multiply(currencyNow.getCurrencyRateOnUZS()),
                currencyNow.getCurrencyRateOnUZS());
        PaymentHistory saved = paymentHistoryRepository.save(history);

        // 2) Yozuv saqlangandan KEYIN obunaning keyingi to'lov sanasi
        //    oldinga suriladi — shu bitta tranzaksiya ichida.
        subscription.advanceToNextPayment();
        return paymentHistoryMapper.toResponse(saved);
    }

    @Override
    public Page<PaymentHistoryResponse> getHistoryForSubscription(Long subscriptionId, Pageable pageable) {
        // isDeleted filtrisiz qidiruv — cancel/delete qilingan obunaning
        // tarixi ham ko'rinishi kerak (talab shunday).
        Long userId = SessionUser.getCurrentUser().getUserId();
        /*List<Subscription> list = subscriptionRepository.findByIdAndUserId(subscriptionId, userId);
        if (list.isEmpty()) {
            throw new CustomNotFoundException("Subscription not found");
        }
        List<PaymentHistory> allById = paymentHistoryRepository
                .findAllById(list.stream().map(Subscription::getId).toList());*/

        return paymentHistoryRepository
                .findBySubscriptionIdOrderByPaymentDateDesc(subscriptionId, userId, pageable)
                .map(paymentHistoryMapper::toResponse);
    }

    @Override
    public Page<PaymentHistoryResponse> getAllHistoryForUser(Pageable pageable) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        return paymentHistoryRepository
                .findBySubscriptionUserIdOrderByPaymentDateDesc(userId, pageable)
                .map(paymentHistoryMapper::toResponse);
    }

    @Override
    @Transactional
    public PaymentHistoryResponse simulatePayment(Long subscriptionId) {
        // Simulyatsiya faqat MAVJUD va ACTIVE obunalar uchun ma'noga ega —
        // PAUSED yoki CANCELLED obuna uchun to'lov "sodir bo'lishi" mumkin emas.
        Long userId = SessionUser.getCurrentUser().getUserId();
        Subscription subscription = subscriptionRepository
                .findByIdAndUserIdAndIsDeletedFalse(subscriptionId, userId)
                .orElseThrow(() -> new CustomNotFoundException("Subscription not found given ID : " + subscriptionId));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ValidationException(
                    "Faqat ACTIVE holatdagi obuna uchun to'lovni simulyatsiya qilish mumkin. Joriy holat: "
                            + subscription.getStatus());
        }
        return recordPayment(subscription);
    }
}
