package uz.java.tenzorsoft.subscribe_master.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.java.tenzorsoft.subscribe_master.dto.SubscriptionRequest;
import uz.java.tenzorsoft.subscribe_master.dto.SubscriptionResponse;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;

import java.math.BigDecimal;

public interface SubscriptionService {

    SubscriptionResponse create(SubscriptionRequest request);

    SubscriptionResponse update(Long subscriptionId, SubscriptionRequest request);

    SubscriptionResponse getById(Long subscriptionId);

    Page<SubscriptionResponse> getAll(SubscriptionStatus status,
                                      Currency currency, BigDecimal minPrice,
                                      BigDecimal maxPrice, Pageable pageable);

    void delete(Long subscriptionId);

    SubscriptionResponse pause(Long subscriptionId);

    SubscriptionResponse resume(Long subscriptionId);

    SubscriptionResponse cancel(Long subscriptionId);
}