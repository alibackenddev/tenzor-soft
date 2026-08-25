package uz.java.tenzorsoft.subscribe_master.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.java.tenzorsoft.subscribe_master.dto.SubscriptionRequest;
import uz.java.tenzorsoft.subscribe_master.dto.SubscriptionResponse;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;
import uz.java.tenzorsoft.subscribe_master.enums.BillingPeriod;
import uz.java.tenzorsoft.subscribe_master.enums.Category;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;
import uz.java.tenzorsoft.subscribe_master.exceptions.CustomNotFoundException;
import uz.java.tenzorsoft.subscribe_master.exceptions.ValidationException;
import uz.java.tenzorsoft.subscribe_master.mapper.SubscriptionMapper;
import uz.java.tenzorsoft.subscribe_master.repository.SubscriptionRepository;
import uz.java.tenzorsoft.subscribe_master.service.SubscriptionService;
import uz.java.tenzorsoft.subscribe_master.specification.SubscriptionSpecification;
import uz.java.tenzorsoft.subscribe_master.util.SessionUser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Override
    @Transactional
    public SubscriptionResponse create(SubscriptionRequest request) {

        if (subscriptionRepository.existsSub(request.name())){
            throw new ValidationException("Subscription already exists");
        }
        Subscription subscription = new Subscription(
                SessionUser.getCurrentUser().getUser(),
                request.name(),
                request.price(),
                Currency.valueOf(request.currency()),
                BillingPeriod.valueOf(request.billingPeriod()),
                Category.valueOf(request.category()),
                LocalDateTime.parse(request.startingDate()));
        subscriptionRepository.save(subscription);
        return subscriptionMapper.toResponse(subscription);
    }

    @Override
    @Transactional
    public SubscriptionResponse update(Long subscriptionId, SubscriptionRequest request) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        Subscription subscription = findOwnedOrThrow(userId, subscriptionId);
        if (subscriptionRepository.existsSub(request.name()) && !subscription.getName().equals(request.name())) {
            throw new ValidationException("Subscription already exists");
        }

        subscription.updateDetails(
                request.name(),
                request.price(),
                Currency.valueOf(request.currency()),
                BillingPeriod.valueOf(request.billingPeriod()),
                Category.valueOf(request.category())
        );
        return subscriptionMapper.toResponse(subscription);
        // Alohida `save()` shart emas — @Transactional tugaganda Hibernate
        // "dirty checking" orqali o'zgargan maydonlarni avtomatik UPDATE qiladi.
    }

    @Override
    public SubscriptionResponse getById(Long subscriptionId) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        System.out.println("Authenticated userId = " + userId);
        return subscriptionMapper.toResponse(findOwnedOrThrow(userId, subscriptionId));
    }

    @Override
    public Page<@NonNull SubscriptionResponse> getAll(SubscriptionStatus status,
                                                      Currency currency, BigDecimal minPrice,
                                                      BigDecimal maxPrice, Pageable pageable) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        Specification<@NonNull Subscription> spec = Specification
                .where(SubscriptionSpecification.belongsToUser(userId))
                .and(SubscriptionSpecification.isNotDeleted())
                .and(SubscriptionSpecification.hasStatus(status))
                .and(SubscriptionSpecification.hasCurrency(currency))
                .and(SubscriptionSpecification.priceBetween(minPrice, maxPrice));

        return subscriptionRepository.findAll(spec, pageable)
                .map(subscriptionMapper::toResponse);
    }

    @Override
    @Transactional
    public void delete(Long subscriptionId) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        Subscription subscription = findOwnedOrThrow(userId, subscriptionId);
        subscription.makeAsDeleted();
        // save() shart emas, dirty checking ishlaydi
    }

    @Override
    @Transactional
    public SubscriptionResponse pause(Long subscriptionId) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        Subscription subscription = findOwnedOrThrow(userId, subscriptionId);
        subscription.pause();
        return subscriptionMapper.toResponse(subscription);
    }

    @Override
    @Transactional
    public SubscriptionResponse resume(Long subscriptionId) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        Subscription subscription = findOwnedOrThrow(userId, subscriptionId);
        subscription.resume();
        return subscriptionMapper.toResponse(subscription);
    }

    @Override
    @Transactional
    public SubscriptionResponse cancel(Long subscriptionId) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        Subscription subscription = findOwnedOrThrow(userId, subscriptionId);
        subscription.cancel();
        return subscriptionMapper.toResponse(subscription);
    }

    private Subscription findOwnedOrThrow(Long userId, Long subscriptionId) {
        return subscriptionRepository.findByIdAndUserIdAndIsDeletedFalse(subscriptionId, userId)
                .orElseThrow(() -> new CustomNotFoundException("Not found Subscription given ID : " + subscriptionId));
    }

    public List<Subscription> findExpiringInTwoDays() {

        LocalDate targetDate = LocalDate.now().plusDays(2);

        LocalDateTime start = targetDate.atStartOfDay();
        LocalDateTime end = targetDate.atTime(LocalTime.MAX);

        List<Subscription> subscriptions = subscriptionRepository
                .findSubscriptionsEndingBetween(start, end);

        if (subscriptions.isEmpty()) {
            log.info("{} sanasida to'lov muddati tugaydigan obunalar topilmadi.", targetDate);
        }
        return subscriptions;
    }
}











/*
public String createSubscription(SubscriptionRequest dto) {
    Subscription subscription = subscriptionMapper.toSubscription(dto);
    String period = dto.getPeriod();
    if (Objects.equals(period, BillingPeriod.WEEKLY.name())) {
        ChronoUnit chronoUnit = ChronoUnit.WEEKS;
        calculateNextPaymentDate(chronoUnit, subscription);
    }
    if (Objects.equals(period, BillingPeriod.MONTHLY.name())) {
        ChronoUnit chronoUnit = ChronoUnit.MONTHS;
        calculateNextPaymentDate(chronoUnit, subscription);
    }
    if (Objects.equals(period, BillingPeriod.YEARLY.name())) {
        ChronoUnit chronoUnit = ChronoUnit.YEARS;
        calculateNextPaymentDate(chronoUnit, subscription);
    }
    subscriptionRepository.save(subscription);
    return "Subscription successfully created";
}

private static void calculateNextPaymentDate(ChronoUnit chronoUnit, Subscription subscription) {
    LocalDateTime startingDate = subscription.getStartingDate();
    LocalDateTime nextPaymentDate = startingDate.plus(1, chronoUnit);
    LocalDateTime now = LocalDateTime.now();
    if (now.isAfter(startingDate) && now.isBefore(nextPaymentDate)) {
        subscription.setNextPaymentDate(nextPaymentDate);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
    }
    if (now.isAfter(nextPaymentDate)) {
        subscription.setNextPaymentDate(nextPaymentDate);
        subscription.setStatus(SubscriptionStatus.PAUSED);
    }
    if (now.isBefore(startingDate)) {
        throw new RuntimeException("Time invalid kiritildi mazgi jigar");
    }
}*/
