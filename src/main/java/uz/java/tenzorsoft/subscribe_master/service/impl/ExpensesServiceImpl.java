package uz.java.tenzorsoft.subscribe_master.service.impl;

import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import uz.java.tenzorsoft.subscribe_master.dto.ExpensesDto;
import uz.java.tenzorsoft.subscribe_master.mapper.PaymentHistoryMapper;
import uz.java.tenzorsoft.subscribe_master.repository.PaymentHistoryRepository;
import uz.java.tenzorsoft.subscribe_master.service.ExpensesService;
import uz.java.tenzorsoft.subscribe_master.util.SessionUser;

@Service
public class ExpensesServiceImpl implements ExpensesService {

    private final PaymentHistoryRepository paymentHistoryRepository;
    private final PaymentHistoryMapper paymentHistoryMapper;

    public ExpensesServiceImpl(PaymentHistoryRepository paymentHistoryRepository, PaymentHistoryMapper paymentHistoryMapper) {
        this.paymentHistoryRepository = paymentHistoryRepository;
        this.paymentHistoryMapper = paymentHistoryMapper;
    }

    public Page<@NonNull ExpensesDto> findAllExpenses(Pageable pageable) {
        Long userId = SessionUser.getCurrentUser().getUserId();
        return paymentHistoryRepository
                .findBySubscriptionUserIdOrderByPaymentDateDesc(userId, pageable).map(paymentHistoryMapper::toExpensesDto);
    }

    public Page<@NonNull ExpensesDto> findAllExpensesBySubscription(Long subscriptionId, Pageable pageable) {
        Long userId = SessionUser.getCurrentUser().getUserId();

        return paymentHistoryRepository
                .findBySubscriptionIdOrderByPaymentDateDesc(subscriptionId, userId, pageable).map(paymentHistoryMapper::toExpensesDto);
    }



}
