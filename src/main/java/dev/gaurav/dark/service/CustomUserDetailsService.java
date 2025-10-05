package dev.gaurav.dark.service;

import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public User loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        log.debug("Loading user by usernameOrEmail: {}", usernameOrEmail);

        User user = userRepository.findByUsernameOrEmailWithRoles(usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));

        log.debug("User found: {} with {} roles", usernameOrEmail, user.getUserRoles().size());
        return user;
    }
}
