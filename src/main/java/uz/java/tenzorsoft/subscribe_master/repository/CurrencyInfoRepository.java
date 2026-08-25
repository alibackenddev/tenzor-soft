package uz.java.tenzorsoft.subscribe_master.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uz.java.tenzorsoft.subscribe_master.entity.CurrencyInfo;

import java.time.LocalDate;

public interface CurrencyInfoRepository extends JpaRepository<CurrencyInfo, Long> {

    @Query(value = "select c from CurrencyInfo c where c.date = :date")
    CurrencyInfo findCurrencyByDate(LocalDate date);
}
