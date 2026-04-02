package ru.ani.kapi.authservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.ani.kapi.authservice.entity.User;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findUserByUserTag(String userTag);
    boolean existsByUserTag(String userTag);
    boolean existsByEmail(String email);
}
