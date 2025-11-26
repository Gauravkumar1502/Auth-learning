package dev.gaurav.dark.service;

import dev.gaurav.dark.entity.*;
import dev.gaurav.dark.exception.EmailAlreadyExistsException;
import dev.gaurav.dark.projection.UserProjection;
import dev.gaurav.dark.repository.RoleRepository;
import dev.gaurav.dark.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public Page<UserProjection> getAll(int page, int size) {
        return userRepository.findAllBy(PageRequest.of(page, size));
    }

    public User register(String email) {
        email = email.trim().toLowerCase();
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            if (user.getMetadata().isEmailVerified()) {
                throw new EmailAlreadyExistsException();
            } else {
                return user;
            }
        } else {
            String localPart = email.substring(0, email.indexOf('@'));
            long totalUsersWithLocalPart = userRepository.countUserByLocalPart(localPart);
            String username = localPart + (totalUsersWithLocalPart != 0 ? totalUsersWithLocalPart : "");
            List<Role> defaultRoles = roleRepository.findByActiveTrueAndIsDefaultTrue();

            UserMetadata userMetadata = UserMetadata.builder().build();
            User newUser = User.builder().username(username).email(email).build();
            newUser.setMetadata(userMetadata);
            newUser.addRoles(defaultRoles);
            return userRepository.save(newUser);
        }
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User assignRole(UUID userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));

        user.addRole(role);
        return userRepository.save(user);
    }

    public User removeRole(UUID userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));

        user.removeRole(role);
        return userRepository.save(user);
    }

    public User updatePassword(UUID userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setCredentialsNonExpired(true);
        return userRepository.save(user);
    }

    public User lockUser(UUID userId, Instant lockUntil) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setAccountNonLocked(false);
        user.setMetadata(user.getMetadata().withLockedUntil(lockUntil));
        return userRepository.save(user);
    }

    public User unlockUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setAccountNonLocked(true);
        user.setMetadata(user.getMetadata().withLockedUntil(null).withFailedLoginAttempts(0));
        return userRepository.save(user);
    }

    public void recordFailedLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            UserMetadata metadata = user.getMetadata();
            metadata.increaseFailedLoginAttempts();

            // Lock account after 5 failed attempts
            if (metadata.getFailedLoginAttempts() >= 5) {
                user.setAccountNonLocked(false);
                metadata.setLockedUntil(Instant.now().plus(Duration.ofMinutes(30)));
                log.warn("User account locked due to failed login attempts: {}", username);
            }
            userRepository.save(user);
        });
    }

    public void recordSuccessfulLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            UserMetadata metadata = user.getMetadata();
            metadata.setFailedLoginAttempts(0);
            metadata.setLastLogin(Instant.now());
            userRepository.save(user);
        });
    }

    @Transactional(readOnly = true)
    public List<User> findInactiveUsers(int daysInactive) {
        Instant cutoffDate = Instant.now().minus(Duration.ofDays(daysInactive));
        return userRepository.findInactiveUsersSince(cutoffDate);
    }

    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("No authenticated user found");
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("User not found: " + authentication.getName()));
    }
}
