package uz.java.tenzorsoft.subscribe_master.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class CurrencyInfo extends BaseEntity {
    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "currency_rate_on_uzs", nullable = false)
    private BigDecimal currencyRateOnUZS;

    public CurrencyInfo(LocalDate date, BigDecimal currencyRateOnUZS) {
        this.date = date;
        this.currencyRateOnUZS = currencyRateOnUZS;
    }

    public CurrencyInfo() {}

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getCurrencyRateOnUZS() {
        return currencyRateOnUZS;
    }
}
