package com.example.ecommerce.domain;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email"),
    @UniqueConstraint(columnNames = "user_name")
})
@Data
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "user_name", length = 50)
    private String userName;
    
    @Column(name = "age")
    private Integer age;
    
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;
    
    @Column(name = "phone", length = 20)
    private String phone;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role = Role.USER;
    
    @Column(name = "address", length = 255)
    private String address;
    
    @Column(name = "password")
    private String password;
    
    @Column(name = "sub_id")
    private Integer subId; // For Google login
    
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    private Provider provider = Provider.SYSTEM;
    
    @Embedded
    private ProfileImage profileImg = new ProfileImage();
    
    @Column(name = "is_confirmed")
    private Boolean isConfirmed = false;
    
    @Column(name = "is_banned")
    private Boolean isBanned = false;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Enums
    public enum Role {
        USER, ADMIN
    }
    
    public enum Provider {
        SYSTEM, GOOGLE
    }
    
    // Nested class for profile image
    @Embeddable
    @Data
    public static class ProfileImage {
        @Column(name = "profile_public_id")
        private String publicId;
        
        @Column(name = "profile_url")
        private String url;
    }
}