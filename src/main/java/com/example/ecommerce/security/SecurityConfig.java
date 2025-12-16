package com.example.ecommerce.security;

import com.example.ecommerce.security.jwt.AuthEntryPointJwtImp;
import com.example.ecommerce.security.jwt.AuthTokenFilter;
import com.example.ecommerce.security.jwt.JwtUtils;
import com.example.ecommerce.security.service.UserDetailsServiceImp;
import com.example.ecommerce.domain.User;
import com.example.ecommerce.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true,
        securedEnabled = true,
        jsr250Enabled = true)
public class SecurityConfig {

    @Autowired
    private AuthEntryPointJwtImp unauthorizedHandler;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImp userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig)
            throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public AuthTokenFilter authTokenFilter() {
        return new AuthTokenFilter(jwtUtils, userDetailsService);
    }

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((requests) ->
                        requests
                                // المسارات العامة - بدون مصادقة
                                .requestMatchers(
                                        "/api/auth/**",          // جميع مسارات المصادقة
                                        "/api/public/**",        // المسارات العامة
                                        "/v3/api-docs/**",       // Swagger
                                        "/swagger-ui/**",        // Swagger UI
                                        "/swagger-resources/**",
                                        "/webjars/**",
                                        "/error",
                                        "/.well-known/**",
                                        "/actuator/**"
                                ).permitAll()

                                // مسارات الواجهات الأمامية
                                .requestMatchers(
                                        "/", "/index.html",
                                        "/static/**", "/assets/**",
                                        "/favicon.ico",
                                        "/*.js", "/*.css", "/*.html"
                                ).permitAll()

                                // OPTIONS requests للـ CORS
                                .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**")
                                .permitAll()

                                // باقي المسارات تحتاج مصادقة
                                .anyRequest().authenticated()
                )
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(unauthorizedHandler)
                )
                .addFilterBefore(authTokenFilter(),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CommandLineRunner initData(PasswordEncoder passwordEncoder) {
        return args -> {
            // إنشاء مستخدم عادي إذا لم يكن موجوداً
            if (!userRepository.existsByEmail("user@example.com")) {
                User user = new User();
                user.setName("Test User");
                user.setEmail("user@example.com");
                user.setPassword(passwordEncoder.encode("password123"));
                user.setRole(User.Role.USER);
                user.setIsConfirmed(true);
                user.setIsBanned(false);
                user.setProvider(User.Provider.SYSTEM);
                userRepository.save(user);
                System.out.println("✅ Created test user: user@example.com");
            }

            if (!userRepository.existsByEmail("admin@example.com")) {
                User admin = new User();
                admin.setName("Admin User");
                admin.setEmail("admin@example.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(User.Role.ADMIN);
                admin.setIsConfirmed(true);
                admin.setIsBanned(false);
                admin.setProvider(User.Provider.SYSTEM);
                userRepository.save(admin);
                System.out.println("✅ Created admin user: admin@example.com");
            }
        };
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:3000", "http://localhost:8080")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }
}