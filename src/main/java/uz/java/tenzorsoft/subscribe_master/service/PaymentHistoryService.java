package uz.java.tenzorsoft.subscribe_master.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.java.tenzorsoft.subscribe_master.dto.PaymentHistoryResponse;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;

public interface PaymentHistoryService {

    /**
     * Berilgan obuna uchun to'lov yozuvini yaratadi va obunaning
     * keyingi to'lov sanasini oldinga suradi. Bu metod ATOMAR bo'lishi shart:
     * yozuv yaratilishi va sana yangilanishi bitta tranzaksiyada bo'lishi kerak.
     */
    PaymentHistoryResponse recordPayment(Subscription subscription);

    Page<PaymentHistoryResponse> getHistoryForSubscription(Long subscriptionId, Pageable pageable);

    Page<PaymentHistoryResponse> getAllHistoryForUser(Pageable pageable);

    /**
     * Real to'lov tizimi (Stripe, Payme, Click va h.k.) ulanmagani uchun,
     * to'lovni qo'lda "simulyatsiya" qilish imkoniyati (test/demo uchun).
     */
    PaymentHistoryResponse simulatePayment(Long subscriptionId);
}