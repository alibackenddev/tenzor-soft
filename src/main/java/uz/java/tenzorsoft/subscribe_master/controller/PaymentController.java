package uz.java.tenzorsoft.subscribe_master.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.java.tenzorsoft.subscribe_master.dto.PaymentHistoryResponse;
import uz.java.tenzorsoft.subscribe_master.service.PaymentHistoryService;

@RestController
public class PaymentController {

    private final PaymentHistoryService paymentHistoryService;

    public PaymentController(PaymentHistoryService paymentHistoryService) {
        this.paymentHistoryService = paymentHistoryService;
    }


    /**
     * Bitta obunaning to'lov tarixi (cancel/delete qilingan bo'lsa ham ko'rinadi).
     */
    @GetMapping("/api/subscriptions/{subscriptionId}/payments")
    public ResponseEntity<Page<PaymentHistoryResponse>> getHistoryForSubscription(
            @PathVariable Long subscriptionId,
            @RequestParam(name = "page", defaultValue = "0", required = false) Integer page,
            @RequestParam(name = "size", defaultValue = "10", required = false) Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
                paymentHistoryService.getHistoryForSubscription(subscriptionId, pageable));
    }

    /**
     * Foydalanuvchining BARCHA obunalari bo'yicha to'lov tarixi (umumiy lenta).
     */
    @GetMapping("/api/payments")
    public ResponseEntity<Page<PaymentHistoryResponse>> getAllHistory(
            @RequestParam(name = "page", defaultValue = "0") Integer page,
            @RequestParam(name = "size", defaultValue = "10")  Integer size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(paymentHistoryService.getAllHistoryForUser(pageable));
    }

    /**
     * To'lovni qo'lda "simulyatsiya" qilish — real to'lov tizimi ulanmagani uchun.
     */
    @PostMapping("/api/subscriptions/{subscriptionId}/payments/simulate")
    public ResponseEntity<PaymentHistoryResponse> simulatePayment(
            @PathVariable Long subscriptionId) {
        PaymentHistoryResponse response = paymentHistoryService.simulatePayment(subscriptionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}