package uz.java.tenzorsoft.subscribe_master.controller;

import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.java.tenzorsoft.subscribe_master.dto.ExpensesDto;
import uz.java.tenzorsoft.subscribe_master.service.ExpensesService;

@RestController
public class ExpensesController {

    private final ExpensesService expensesService;

    public ExpensesController(ExpensesService expensesService) {
        this.expensesService = expensesService;
    }

    @GetMapping("/get-all")
    public ResponseEntity<Page<ExpensesDto>> getAllExpenses(
            @RequestParam(name = "page", defaultValue = "0", required = false) Integer page,
            @RequestParam(name = "size", defaultValue = "10", required = false) Integer size

    ) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<@NonNull ExpensesDto> allExpenses = expensesService.findAllExpenses(pageable);
        return ResponseEntity.ok(allExpenses);
    }

    @GetMapping("/get-one/{id}")
    public ResponseEntity<Page<ExpensesDto>> getExpense(
            @PathVariable Long id,
            @RequestParam(name = "page", defaultValue = "0", required = false) Integer page,
            @RequestParam(name = "size", defaultValue = "10", required = false) Integer size
    ) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<ExpensesDto> allExpensesBySubscription = expensesService.findAllExpensesBySubscription(id, pageable);
        return ResponseEntity.ok(allExpensesBySubscription);
    }
}
