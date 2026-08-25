package uz.java.tenzorsoft.subscribe_master.entity;

import jakarta.persistence.*;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_history")
public class PaymentHistory extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Currency currency;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Column(name = "payment_expire_date")
    private LocalDateTime paymentExpireDate;

    @Column(name = "on_uzs", nullable = false)
    private BigDecimal onUZS;

    @Column(name = "currency_value", nullable = false)
    private BigDecimal currencyValue;

    protected PaymentHistory() {}

    public PaymentHistory(Subscription subscription, BigDecimal amount, Currency currency, LocalDateTime paymentDate, LocalDateTime paymentExpireDate, BigDecimal onUZS, BigDecimal currencyValue) {
        this.subscription = subscription;
        this.amount = amount;
        this.currency = currency;
        this.paymentDate = paymentDate;
        this.paymentExpireDate = paymentExpireDate;
        this.onUZS = onUZS;
        this.currencyValue = currencyValue;
    }

    public Long getId() { return super.getId(); }
    public Subscription getSubscription() { return subscription; }
    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public BigDecimal getOnUZS() { return onUZS; }
    public BigDecimal getCurrencyValue() { return currencyValue; }
    public LocalDateTime getPaymentExpireDate() {return paymentExpireDate;}
}
