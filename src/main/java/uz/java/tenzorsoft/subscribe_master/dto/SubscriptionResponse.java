package uz.java.tenzorsoft.subscribe_master.dto;

import uz.java.tenzorsoft.subscribe_master.enums.BillingPeriod;
import uz.java.tenzorsoft.subscribe_master.enums.Category;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SubscriptionResponse(
        Long id,
        String name,
        BigDecimal price,
        Currency currency,
        BillingPeriod billingPeriod,
        Category category,
        LocalDate startingDate,
        LocalDate nextPaymentDate,
        SubscriptionStatus status,
        LocalDateTime createdDate,
        LocalDateTime modifiedDate

) {
}
