package uz.java.tenzorsoft.subscribe_master.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.java.tenzorsoft.subscribe_master.entity.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Query(value = "select r from RefreshToken r where r.token = :token")
    Optional<RefreshToken> findByToken(@Param(value = "token") String token);

    @Modifying
    @Query(value = "update RefreshToken set revoked = true where userId = :id and revoked = false")
    void revoke(@Param(value = "id") Long id);
}
