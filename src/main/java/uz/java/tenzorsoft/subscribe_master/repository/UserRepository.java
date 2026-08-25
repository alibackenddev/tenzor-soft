package uz.java.tenzorsoft.subscribe_master.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.java.tenzorsoft.subscribe_master.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    @Query(value = "select u from User u where u.username = :username")
    Optional<User> findByUsername(@Param(value = "username") String username);

    @Query(value = "select exists(select u from User u where u.username = :username)")
    boolean existsByUsername(@Param(value = "username") String username);

    @Query(value = "select exists(from User where email = :email)")
    boolean existsByEmail(@Param(value = "email") String email);
}
