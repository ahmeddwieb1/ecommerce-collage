package com.example.ecommerce.security;

import com.example.ecommerce.User.domain.AppRole;
import com.example.ecommerce.User.domain.Role;
import com.example.ecommerce.User.domain.User;
import com.example.ecommerce.User.repo.RoleRepository;
import com.example.ecommerce.User.repo.UserRepository;
import com.example.ecommerce.security.jwt.AuthEntryPointJwtImp;
import com.example.ecommerce.security.jwt.AuthTokenFilter;
import com.example.ecommerce.security.jwt.JwtUtils;
import com.example.ecommerce.security.service.UserDetailsServiceImp;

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


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true,
        securedEnabled = true,
        jsr250Enabled = true)
public class securityConfig {

    @Autowired
    private AuthEntryPointJwtImp unauthorizedHandler;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private UserDetailsServiceImp userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager
            (AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public AuthTokenFilter authtokenfilter() {
        return new AuthTokenFilter(jwtUtils, userDetailsService);
    }

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests((requests) ->
                requests
                        .requestMatchers("/api/auth/public/**","/actuator/**").permitAll()

                        .requestMatchers(
                                "/", "/index.html"
                        ).permitAll()
                        .requestMatchers(
                                "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml",
                                "/swagger-ui.html", "/swagger-ui/**",
                                "/swagger-resources/**", "/configuration/ui", "/configuration/security",
                                "/webjars/**"
                        ).permitAll()

                        .requestMatchers("/.well-known/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated());

        http.csrf(AbstractHttpConfigurer::disable);
        http.cors(Customizer.withDefaults());
        http.exceptionHandling(exception ->
                exception.authenticationEntryPoint(unauthorizedHandler));
        http.addFilterBefore(authtokenfilter(),
                UsernamePasswordAuthenticationFilter.class);
        return (SecurityFilterChain) http.build();
    }

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepo, UserRepository userRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            Role userRole = roleRepo.findByRolename(AppRole.Role_USER)
                    .orElseGet(() -> roleRepo.save(new Role(AppRole.Role_USER)));
            Role adminRole = roleRepo.findByRolename(AppRole.ROLE_ADMIN)
                    .orElseGet(() -> roleRepo.save(new Role(AppRole.ROLE_ADMIN)));
            if (userRepo.existsByUsername("user1")) {
                User user1 = new User("user1", "user1@gmail.com", passwordEncoder.encode("password1"));
                local_signup(userRepo, userRole, user1);
            }
            if (userRepo.existsByUsername("admin")) {
                User admin = new User("admin", "admin@gmail.com", passwordEncoder.encode("adminpass"));
                local_signup(userRepo, adminRole, admin);
            }
        };
    }

    private void local_signup(UserRepository userRepo, Role userRole, User admin) {
        admin.setRole(userRole);
        userRepo.save(admin);
    }

//    @Bean
//    public WebMvcConfigurer corsConfigurer() {
//        return new WebMvcConfigurer() {
//            @Override
//            public void addCorsMappings(CorsRegistry registry) {
//                registry.addMapping("/**")
//                        .allowedOrigins("*")
//                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
//                        .allowedHeaders("*");
//            }
//        };
//    }

}
