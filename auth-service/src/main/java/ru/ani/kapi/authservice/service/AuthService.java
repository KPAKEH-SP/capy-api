package ru.ani.kapi.authservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ani.kapi.authservice.client.ProfileServiceClient;
import ru.ani.kapi.authservice.dto.JwtAuthenticationDto;
import ru.ani.kapi.authservice.dto.UserCredentialDto;
import ru.ani.kapi.authservice.dto.UserDto;
import ru.ani.kapi.authservice.dto.UserResponseDto;
import ru.ani.kapi.authservice.entity.User;
import ru.ani.kapi.authservice.repository.UserRepository;
import ru.ani.kapi.authservice.security.CustomUserDetails;
import ru.ani.kapi.authservice.security.jwt.JwtService;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final ProfileServiceClient profileServiceClient;

    public UserResponseDto authMe(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        return UserResponseDto.builder()
                .id(userDetails.user().getUserId())
                .tag(userDetails.user().getUserTag())
                .build();
    }

    public JwtAuthenticationDto signIn(UserCredentialDto userCredentialDto) throws AuthenticationException {
        User user = findByCredentials(userCredentialDto);
        return jwtService.generateAuthenticationToken(user.getUserTag(), user.getUserId());
    }

    public JwtAuthenticationDto refreshToken(String refreshToken) throws Exception {
        if (refreshToken != null && jwtService.validateToken(refreshToken)) {
            User user = findByUserTag(jwtService.getUserTag(refreshToken));
            return jwtService.refreshAccessToken(user.getUserTag(), user.getUserId(), refreshToken);
        }
        throw new BadCredentialsException("Invalid refresh token");
    }

    @Transactional
    public JwtAuthenticationDto addUser(UserDto userDto) {
        User user = new User();
        user.setUserTag(userDto.getUserTag());
        user.setEmail(userDto.getEmail());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setCreatedAt(Instant.now());
        user = userRepository.save(user);

        profileServiceClient.createProfile(user.getUserId(), user.getUserTag());

        return jwtService.generateAuthenticationToken(user.getUserTag(), user.getUserId());
    }

    private User findByCredentials(UserCredentialDto userCredentialDto) throws AuthenticationException {
        Optional<User> optionalUser = userRepository.findUserByUserTag(userCredentialDto.getUserTag());

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (passwordEncoder.matches(userCredentialDto.getPassword(), user.getPassword())) {
                return user;
            }
        }

        throw new BadCredentialsException("Invalid credentials");
    }

    private User findByUserTag(String userTag) throws Exception {
        return userRepository.findUserByUserTag(userTag).orElseThrow(() -> new Exception(String.format("User with user tag %s not found", userTag)));
    }
}
