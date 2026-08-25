package uz.java.tenzorsoft.subscribe_master.repository;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, String>, JpaSpecificationExecutor<Subscription> {

    @Query(value = "select s from Subscription s join fetch s.user where s.nextPaymentDate between :start and :end and s.status = 'ACTIVE'")
    List<Subscription> findSubscriptionsEndingBetween(LocalDateTime start, LocalDateTime end);

    @Query(value = "select s from Subscription s where s.id = :id and s.user.id = :userId and s.isDeleted = false")
    Optional<Subscription> findByIdAndUserIdAndIsDeletedFalse(Long id, Long userId);

    @Query(value = "select s from Subscription s where s.id = :subscriptionId and s.user.id = :userId")
    List<Subscription> findByIdAndUserId(Long subscriptionId, Long userId);

    @Query(value = "select exists (select s from Subscription s where s.name = :name)")
    boolean existsSub(String name);
}
