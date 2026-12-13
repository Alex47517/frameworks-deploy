package edu.sumdu.persistence;

import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    java.util.Optional<UserEntity> findByUsername(String username);
    java.util.Optional<UserEntity> findByConfirmation(String confirmation);
}
