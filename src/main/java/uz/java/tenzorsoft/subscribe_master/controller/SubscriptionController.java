package uz.java.tenzorsoft.subscribe_master.controller;

import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import uz.java.tenzorsoft.subscribe_master.dto.SubscriptionRequest;
import uz.java.tenzorsoft.subscribe_master.dto.SubscriptionResponse;
import uz.java.tenzorsoft.subscribe_master.enums.Currency;
import uz.java.tenzorsoft.subscribe_master.enums.SubscriptionStatus;
import uz.java.tenzorsoft.subscribe_master.service.impl.SubscriptionServiceImpl;

import java.math.BigDecimal;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subscription")
public class SubscriptionController {


    private final SubscriptionServiceImpl subscriptionServiceImpl;


    @PostMapping("/create")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<@NonNull SubscriptionResponse> createSubscription(
            @Valid
            @RequestBody SubscriptionRequest dto) {
        SubscriptionResponse subscriptionResponse = subscriptionServiceImpl.create(dto);
        return new ResponseEntity<>(subscriptionResponse, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<SubscriptionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.ok(subscriptionServiceImpl.update(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<SubscriptionResponse> getById(@PathVariable Long id) {
        log.info("Getting subscription with id:  {}", id);
        return ResponseEntity.ok(subscriptionServiceImpl.getById(id));
    }

    @GetMapping("/all")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<Page<SubscriptionResponse>> getAll(
            @RequestParam(required = false, defaultValue = "ACTIVE") SubscriptionStatus status,
            @RequestParam(required = false, defaultValue = "USD") Currency currency,
            @RequestParam(required = false, defaultValue = "3") BigDecimal minPrice,
            @RequestParam(required = false, defaultValue = "30") BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false, defaultValue = "id") String sort

            /*Pageable pageable*/) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(sort).ascending());
        return ResponseEntity.ok(
                subscriptionServiceImpl.getAll(status, currency, minPrice, maxPrice, pageRequest)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        subscriptionServiceImpl.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/pause")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<SubscriptionResponse> pause(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionServiceImpl.pause(id));
    }

    @PatchMapping("/{id}/resume")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<SubscriptionResponse> resume(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionServiceImpl.resume(id));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize(value = "isAuthenticated()")
    public ResponseEntity<SubscriptionResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionServiceImpl.cancel(id));
    }
}
