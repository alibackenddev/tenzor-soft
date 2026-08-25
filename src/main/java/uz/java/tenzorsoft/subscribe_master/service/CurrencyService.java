package uz.java.tenzorsoft.subscribe_master.service;

import uz.java.tenzorsoft.subscribe_master.dto.CurrencyInfoResponse;

import java.time.LocalDate;

public interface CurrencyService {

    CurrencyInfoResponse getCurrency(LocalDate date);
}
