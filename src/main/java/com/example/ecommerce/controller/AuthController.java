package com.example.ecommerce.controller;


import com.example.ecommerce.security.dto.*;
import com.example.ecommerce.security.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.signup(request));
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }
    
//    @PostMapping("/confirm-email")
//    public ResponseEntity<?> confirmEmail(@RequestParam String email,
//                                          @RequestParam String otp) {
//        authService.confirmEmail(email, otp);
//        return ResponseEntity.ok("Email confirmed successfully");
//    }
    
//    @PostMapping("/google")
//    public ResponseEntity<AuthResponse> googleSignin(@RequestBody String idToken) {
//        return ResponseEntity.ok(authService.authenticateWithGoogle(idToken));
//    }
//
//    @PostMapping("/refresh-token")
//    public ResponseEntity<AuthResponse> refreshToken(@CookieValue(name = "refreshToken") String refreshToken) {
//        return ResponseEntity.ok(authService.refreshToken(refreshToken));
//    }
}