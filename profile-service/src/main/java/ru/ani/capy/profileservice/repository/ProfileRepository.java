package ru.ani.capy.profileservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ani.capy.profileservice.entity.Profile;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    List<Profile> findAllByUserIdIn(Collection<UUID> userIds);

    Optional<Profile> findProfileByUserTag(String userTag);
}
