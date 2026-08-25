package uz.java.tenzorsoft.subscribe_master.dto;

import java.math.BigDecimal;
import java.time.LocalDate;


public class CurrencyInfoResponse {
    private final LocalDate date;
    private final BigDecimal currencyRateOnUZS;

    public CurrencyInfoResponse(LocalDate date, BigDecimal currencyRateOnUZS) {
        this.date = date;
        this.currencyRateOnUZS = currencyRateOnUZS;
    }

    public BigDecimal getCurrencyRateOnUZS() {
        return currencyRateOnUZS;
    }

    public LocalDate getDate() {
        return date;
    }
}
