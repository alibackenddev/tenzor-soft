package uz.java.tenzorsoft.subscribe_master.dto;

import uz.java.tenzorsoft.subscribe_master.enums.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentHistoryResponse(
        Long id,
        Long subscriptionId,
        String subscriptionName,
        LocalDateTime paymentDate,
        BigDecimal amount,
        Currency currency,
        BigDecimal onUZS,
        BigDecimal currencyValue

) {
}
