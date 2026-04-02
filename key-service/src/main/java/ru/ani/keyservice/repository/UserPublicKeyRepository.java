package ru.ani.keyservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ani.keyservice.entity.UserPublicKey;

import java.util.UUID;

public interface UserPublicKeyRepository extends JpaRepository<UserPublicKey, UUID> {
}
