package uz.java.tenzorsoft.subscribe_master.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import uz.java.tenzorsoft.subscribe_master.dto.ExpensesDto;
import uz.java.tenzorsoft.subscribe_master.dto.PaymentHistoryResponse;
import uz.java.tenzorsoft.subscribe_master.entity.PaymentHistory;

@Mapper(componentModel = "spring")
public interface PaymentHistoryMapper {

    @Mapping(target = "subscriptionId", source = "subscription.id")
    @Mapping(target = "subscriptionName", source = "subscription.name")
    PaymentHistoryResponse toResponse(PaymentHistory paymentHistory);


    //@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    @Mapping(target = "name", source = "subscription.name")
    @Mapping(target = "price", source = "subscription.price")
    @Mapping(target = "category", source = "subscription.category")
    ExpensesDto toExpensesDto(PaymentHistory paymentHistory);
}