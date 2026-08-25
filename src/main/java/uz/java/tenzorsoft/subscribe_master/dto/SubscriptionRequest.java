package uz.java.tenzorsoft.subscribe_master.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import uz.java.tenzorsoft.subscribe_master.annotation.ValidDateTimeValidator;
import uz.java.tenzorsoft.subscribe_master.annotation.ValidEnum;
import uz.java.tenzorsoft.subscribe_master.enums.BillingPeriod;
import uz.java.tenzorsoft.subscribe_master.enums.Category;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;

import java.math.BigDecimal;

/*@Getter
@Setter*/
public record SubscriptionRequest(
        @NotBlank
        String name,

        String description,

        @NotNull
        @Positive
        BigDecimal price,

        @NotBlank
        @ValidEnum(enumClass = Currency.class)
        String currency,

        @NotBlank
        @ValidDateTimeValidator
        String startingDate,

        @NotBlank
        @ValidEnum(enumClass = BillingPeriod.class)
        String billingPeriod,

        @NotBlank
        @ValidEnum(enumClass = SubscriptionStatus.class)
        String status,

        @ValidEnum(enumClass = Category.class)
        @NotNull String category) {
}
