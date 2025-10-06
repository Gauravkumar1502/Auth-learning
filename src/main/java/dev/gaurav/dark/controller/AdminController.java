package dev.gaurav.dark.controller;

import dev.gaurav.dark.common.ApiResponse;
import dev.gaurav.dark.common.PagedResponse;
import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final UserRepository userRepository;

    @GetMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public String admin() {
        return "Hello Admin";
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> getUsers(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse
                .success(PagedResponse
                        .from(userRepository.findAllBy(pageable))));
    }
}
