package uz.java.tenzorsoft.subscribe_master.service;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import uz.java.tenzorsoft.subscribe_master.dto.ExpensesDto;

public interface ExpensesService {

    Page<ExpensesDto> findAllExpenses(Pageable pageable);

    Page<ExpensesDto> findAllExpensesBySubscription(Long id,Pageable pageable);

}
