package uz.java.tenzorsoft.subscribe_master.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import uz.java.tenzorsoft.subscribe_master.enums.BillingPeriod;
import uz.java.tenzorsoft.subscribe_master.enums.Category;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@Table(name = "subscriptions")
public class Subscription extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscriber_id", nullable = false)
    private User user;

    @Column(name = "name", unique = true, nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "price", nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false)
    private Currency currency;

    @Column(name = "starting_date", nullable = false)
    private LocalDateTime startingDate;

    @Column(name = "next_payment_date", nullable = false)
    private LocalDateTime nextPaymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "period")
    private BillingPeriod billingPeriod;

    /*@Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;*/

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SubscriptionStatus status;

   /* @Version
    private Long version;*/


    protected Subscription() {
        // JPA uchun majburiy bo'sh konstruktor
    }

    public Subscription(User user, String name, BigDecimal price, Currency currency,
                        BillingPeriod billingPeriod, Category category, LocalDateTime startDate) {
        this.user = user;
        this.name = name;
        this.price = price;
        this.currency = currency;
        this.billingPeriod = billingPeriod;
        this.category = category;
        this.startingDate = startDate;
        this.nextPaymentDate = billingPeriod.next(startDate);
        this.status = SubscriptionStatus.ACTIVE;
    }

    public void pause() {
        this.status = SubscriptionStatus.PAUSED;
    }

    public void resume() {
        this.status = SubscriptionStatus.ACTIVE;
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
    }

    public void advanceToNextPayment() {
        this.nextPaymentDate = this.billingPeriod.next(this.nextPaymentDate);
    }

    /*public void markDeleted() {
        this.isDeleted = true;
    }*/


    public void updateDetails(String name, BigDecimal price, Currency currency,
                              BillingPeriod billingPeriod, Category category) {
        this.name = name;
        this.price = price;
        this.currency = currency;
        this.billingPeriod = billingPeriod;
        this.category = category;
    }


    public Long getId() { return super.getId(); }
    public User getUser() { return user; }
    public String getName() { return name; }
    public String getDescription() {return description;}
    public BigDecimal getPrice() { return price; }
    public Currency getCurrency() { return currency; }
    public BillingPeriod getBillingPeriod() { return billingPeriod; }
    public Category getCategory() { return category; }
    public LocalDateTime getStartingDate() { return startingDate; }
    public LocalDateTime getNextPaymentDate() { return nextPaymentDate; }
    public SubscriptionStatus getStatus() { return status; }
    public boolean isDeleted() { return super.isDeleted(); }
   /* public Long getVersion() { return version; }*/

}
