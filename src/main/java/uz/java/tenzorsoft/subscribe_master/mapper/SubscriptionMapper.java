package uz.java.tenzorsoft.subscribe_master.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import uz.java.tenzorsoft.subscribe_master.dto.SubscriptionResponse;
import uz.java.tenzorsoft.subscribe_master.entity.Subscription;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    @Mapping(target = "createdDate", source = "createdDate")
    @Mapping(target = "modifiedDate", source = "modifiedDate")
    @Mapping(target = "startingDate", expression = "java(subscription.getStartingDate().toLocalDate())")
    @Mapping(target = "nextPaymentDate", expression = "java(subscription.getNextPaymentDate().toLocalDate())")
    SubscriptionResponse toResponse(Subscription subscription);
}
