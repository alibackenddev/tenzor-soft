package uz.java.tenzorsoft.subscribe_master.repository;

import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.java.tenzorsoft.subscribe_master.entity.PaymentHistory;

public interface PaymentHistoryRepository extends JpaRepository<PaymentHistory, Long> {

    @Query(value = "select p from PaymentHistory p where p.subscription.id = :subscriptionId and p.subscription.user.id = :userId order by p.paymentDate desc")
    Page<@NonNull PaymentHistory> findBySubscriptionIdOrderByPaymentDateDesc(Long subscriptionId, Long userId, Pageable pageable);

    @Query(value = "select p from PaymentHistory p where p.subscription.user.id = :userId order by p.paymentDate desc")
    Page<@NonNull PaymentHistory> findBySubscriptionUserIdOrderByPaymentDateDesc(Long userId, Pageable pageable);
}
