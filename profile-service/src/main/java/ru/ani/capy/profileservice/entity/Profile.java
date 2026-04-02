package ru.ani.capy.profileservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Entity
@Table(name = "profiles")
@NoArgsConstructor
public class Profile {
    @Id
    private UUID userId;

    private String userTag;
    private String showedUsername;
    private String avatarUrl;
}
