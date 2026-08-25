package uz.java.tenzorsoft.subscribe_master.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.java.tenzorsoft.subscribe_master.dto.AuthResponse;
import uz.java.tenzorsoft.subscribe_master.dto.AuthUser;
import uz.java.tenzorsoft.subscribe_master.dto.UserInfo;
import uz.java.tenzorsoft.subscribe_master.service.impl.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserInfo> getMe() {
        return ResponseEntity.ok(authService.getCurrentUser());
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody
            @Valid AuthUser authUser) {
        authService.register(authUser);
        return ResponseEntity.ok("user.successfully.registered");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestParam String username,
            @RequestParam String password) {
        return ResponseEntity.ok(authService.login(username, password));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestParam String refreshToken) {
        return ResponseEntity.ok(authService.refresh(refreshToken));
    }
}
