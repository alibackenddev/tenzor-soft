package uz.java.tenzorsoft.subscribe_master.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.java.tenzorsoft.subscribe_master.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    @Query(value = "select r from Role r where r.code = :code")
    Optional<Role> findByCode(@Param("code") String code);
}
