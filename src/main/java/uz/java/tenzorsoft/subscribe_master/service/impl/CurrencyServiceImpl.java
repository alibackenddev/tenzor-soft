package uz.java.tenzorsoft.subscribe_master.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.java.tenzorsoft.subscribe_master.dto.CurrencyInfoResponse;
import uz.java.tenzorsoft.subscribe_master.entity.CurrencyInfo;
import uz.java.tenzorsoft.subscribe_master.exceptions.CustomNotFoundException;
import uz.java.tenzorsoft.subscribe_master.mapper.CurrencyMapper;
import uz.java.tenzorsoft.subscribe_master.repository.CurrencyInfoRepository;
import uz.java.tenzorsoft.subscribe_master.service.CurrencyService;
import uz.java.tenzorsoft.subscribe_master.util.CachePrefix;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Random;

@Service
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyInfoRepository currencyInfoRepository;
    private final CacheManagerService cacheManagerService;
    private final CurrencyMapper currencyMapper;

    public CurrencyServiceImpl(CurrencyInfoRepository currencyInfoRepository, CacheManagerService cacheManagerService, CurrencyMapper currencyMapper) {
        this.currencyInfoRepository = currencyInfoRepository;
        this.cacheManagerService = cacheManagerService;
        this.currencyMapper = currencyMapper;
    }

    @Override
    @Transactional
    public CurrencyInfoResponse getCurrency(LocalDate date) {
        Object o = cacheManagerService.get(date.toString(), CachePrefix.CURRENCY);
        if (o != null) {
            return (CurrencyInfoResponse) o;
        }

        CurrencyInfo currencyInfo = currencyInfoRepository
                .findCurrencyByDate(date);
        if (currencyInfo != null) {
            return currencyMapper.toResponse(currencyInfo);
        }


        Random rand = new Random();
        Double v = (Double) rand.nextDouble(12000, 13000);
        long val = v.longValue();
        BigDecimal currency = BigDecimal.valueOf(val);
        CurrencyInfo entity = new CurrencyInfo(LocalDate.now(), currency);
        currencyInfoRepository.save(entity);
        cacheManagerService.put(entity.getDate(), CachePrefix.CURRENCY, entity);
        return new CurrencyInfoResponse(LocalDate.now(), currency);
    }
}
