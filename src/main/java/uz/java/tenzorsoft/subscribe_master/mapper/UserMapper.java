package uz.java.tenzorsoft.subscribe_master.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import uz.java.tenzorsoft.subscribe_master.dto.AuthUser;
import uz.java.tenzorsoft.subscribe_master.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "password", source = "password", ignore = true)
    User toUser(AuthUser authUser);
}
