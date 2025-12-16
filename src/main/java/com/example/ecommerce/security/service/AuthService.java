package com.example.ecommerce.security.service;

import com.example.ecommerce.domain.User;
import com.example.ecommerce.repo.UserRepository;
import com.example.ecommerce.security.dto.*;
import com.example.ecommerce.security.jwt.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthResponse signup(RegisterRequest request) {
        // التحقق من عدم وجود المستخدم مسبقاً
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        if (request.getUserName() != null && userRepository.existsByUserName(request.getUserName())) {
            throw new RuntimeException("Username already exists");
        }

        // إنشاء المستخدم الجديد
        User user = new User();
        user.setName(request.getName());
        user.setUserName(request.getUserName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAge(request.getAge());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setRole(User.Role.USER); // افتراضي
        user.setIsConfirmed(false); // يحتاج تأكيد
        user.setIsBanned(false);
        user.setProvider(User.Provider.SYSTEM);

        User savedUser = userRepository.save(user);
        
        // إرسال OTP للتأكيد (يتم لاحقاً)
        // emailQueue.add("sendEmail", Map.of("type", "confirmation", "email", savedUser.getEmail()));
        
        // توليد التوكن
        String jwt = jwtUtils.generateTokenFromUsername(
            org.springframework.security.core.userdetails.User.builder()
                .username(savedUser.getEmail())
                .password("")
                .authorities("ROLE_USER")
                .build()
        );

        return AuthResponse.builder()
                .token(jwt)
                .email(savedUser.getEmail())
                .userName(savedUser.getUserName())
                .message("Signup successful. Please confirm your email.")
                .build();
    }

    public AuthResponse authenticate(AuthRequest request) {
        // المصادقة
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // الحصول على تفاصيل المستخدم
        UserDetailsImp userDetails = (UserDetailsImp) authentication.getPrincipal();
        
        // التحقق من الحظر والتأكيد
        if (!userDetails.isEnabled()) {
            throw new RuntimeException("Please confirm your email first");
        }
        
        if (!userDetails.isAccountNonLocked()) {
            throw new RuntimeException("Your account has been suspended");
        }

        String jwt = jwtUtils.generateTokenFromUsername(userDetails);

        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return AuthResponse.builder()
                .token(jwt)
                .email(userDetails.getEmail())
                .userName(userDetails.getUsername())
                .roles(roles)
                .message("Login successful")
                .build();
    }

    @Transactional
    public void confirmEmail(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.getIsConfirmed()) {
            throw new RuntimeException("Email already confirmed");
        }

        // التحقق من OTP (يتم لاحقاً مع Redis)
        // String savedOtp = redisTemplate.opsForValue().get("otp_" + email);
        // if (!passwordEncoder.matches(otp, savedOtp)) {
        //     throw new RuntimeException("Invalid OTP");
        // }
        
        user.setIsConfirmed(true);
        userRepository.save(user);
        
        // حذف OTP من Redis
        // redisTemplate.delete("otp_" + email);
    }
}