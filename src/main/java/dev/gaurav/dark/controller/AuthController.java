package dev.gaurav.dark.controller;

import dev.gaurav.dark.common.ApiResponse;
import dev.gaurav.dark.dto.AuthResponse;
import dev.gaurav.dark.dto.LoginRequest;
import dev.gaurav.dark.dto.RegisterRequest;
import dev.gaurav.dark.enums.PlatformType;
import dev.gaurav.dark.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Platform", required = true) PlatformType platform
    ) {
        return ResponseEntity.ok().body(ApiResponse.success(authService.login(request, platform)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(
            @Valid @RequestBody RegisterRequest request,
            @RequestHeader(value = "X-Platform", required = true) PlatformType platform
    ) {
        return ResponseEntity.ok().body(ApiResponse.created(authService.register(request, platform)));
    }

    @GetMapping("/test")
    public String test() {
        return "ok";
    }
}
