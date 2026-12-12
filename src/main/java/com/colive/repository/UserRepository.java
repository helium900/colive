package com.colive.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.colive.entities.User;
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByStatusTrueAndIdNot(Long id);
}
