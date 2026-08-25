package uz.java.tenzorsoft.subscribe_master.mapper;

import org.mapstruct.Mapper;
import uz.java.tenzorsoft.subscribe_master.dto.CurrencyInfoResponse;
import uz.java.tenzorsoft.subscribe_master.entity.CurrencyInfo;

@Mapper(componentModel = "spring")
public interface CurrencyMapper {

    CurrencyInfoResponse toResponse(CurrencyInfo currencyInfo);
}
