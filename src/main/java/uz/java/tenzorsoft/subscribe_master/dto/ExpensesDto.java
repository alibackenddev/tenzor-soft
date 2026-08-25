package uz.java.tenzorsoft.subscribe_master.dto;

import uz.java.tenzorsoft.subscribe_master.entity.Subscription;
import uz.java.tenzorsoft.subscribe_master.enums.Category;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public class ExpensesDto {

    private String name;
    private BigDecimal price;
    private Category category;
    private Currency currency;
    private BigDecimal currencyValue;
    private LocalDateTime paymentDate;
    private BigDecimal onUZS;

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Category getCategory() {
        return category;
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getCurrencyValue() {
        return currencyValue;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public BigDecimal getOnUZS() {
        return onUZS;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public void setCurrencyValue(BigDecimal currencyValue) {
        this.currencyValue = currencyValue;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public void setOnUZS(BigDecimal onUZS) {
        this.onUZS = onUZS;
    }
}
