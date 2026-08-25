package uz.java.tenzorsoft.subscribe_master.specification;

import org.springframework.data.jpa.domain.Specification;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;

import java.math.BigDecimal;

public final class SubscriptionSpecification {

    private SubscriptionSpecification() {
    }

    public static Specification<Subscription> belongsToUser(Long userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Subscription> isNotDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("isDeleted"));
    }

    public static Specification<Subscription> hasStatus(SubscriptionStatus status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Subscription> hasCurrency(Currency currency) {
        return (root, query, cb) ->
                currency == null ? null : cb.equal(root.get("currency"), currency);
    }

    public static Specification<Subscription> priceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            if (min == null && max == null) return null;
            if (min != null && max != null) return cb.between(root.get("price"), min, max);
            if (min != null) return cb.greaterThanOrEqualTo(root.get("price"), min);
            return cb.lessThanOrEqualTo(root.get("price"), max);
        };
    }
}
