//package com.example.ecommerce.User.controller;
//
//import com.example.ecommerce.User.DTO.UserDTO;
//import com.example.ecommerce.User.domain.AppRole;
//import com.example.ecommerce.User.domain.Role;
//import com.example.ecommerce.User.domain.User;
//import com.example.ecommerce.User.repo.UserRepository;
//import com.example.ecommerce.User.service.UserService;
//import com.example.ecommerce.security.request.SignupRequest;
//import com.example.ecommerce.security.response.MessageResponse;
//import io.swagger.v3.oas.annotations.responses.ApiResponse;
//import jakarta.validation.Valid;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.Set;
//
//
//@RestController
//@RequestMapping(value = "/api/users", produces = MediaType.APPLICATION_JSON_VALUE)
//public class UserResource {
//
//    private final PasswordEncoder passwordEncoder;
//    private final UserService userService;
//    private final UserRepository userRepo;
//
//    public UserResource(PasswordEncoder passwordEncoder, final UserService userService, UserRepository userrepo) {
//        this.passwordEncoder = passwordEncoder;
//        this.userService = userService;
//        this.userRepo = userrepo;
//    }
//
//    @GetMapping
//    public ResponseEntity<List<UserDTO>> getAllUsers() {
//        return ResponseEntity.ok(userService.findAll());
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<UserDTO> getUser(@PathVariable(name = "id") final Long id) {
//        return ResponseEntity.ok(userService.get(id));
//    }
//
//    @PostMapping("/signup")
//    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
//        if (userRepo.existsByUsername(signUpRequest.getUsername())
//                || userRepo.existsByEmail(signUpRequest.getEmail())) {
//            return ResponseEntity
//                    .badRequest()
//                    .body(new MessageResponse("Error: Username or Email is already in use!"));
//        }
//        String password = signUpRequest.getPassword();
//
//        String validpassword = passwordEncoder.encode(password);
//        // Create new user's account
//        User user = new User(signUpRequest.getUsername(),
//                signUpRequest.getEmail(),
//                validpassword);
//
//        Set<String> strRoles = signUpRequest.getRoles();
//        Role role;
//
//        if (strRoles == null || strRoles.isEmpty()) {
//            role = roleRepo.findByRolename(AppRole.Role_USER)
//                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
//        } else {
//            String roleStr = strRoles.iterator().next();
//            if (roleStr.equalsIgnoreCase("ADMIN")) {
//                return ResponseEntity
//                        .badRequest()
//                        .body(new MessageResponse("Error: Admin role is restricted and cannot be assigned!"));
//            } else {
//                role = roleRepo.findByRolename(AppRole.Role_USER)
//                        .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
//            }
//        }
//        user.setRole(role);
//        userRepo.save(user);
//
//        UserDTO userDTO = UserMapper.toUserDTO(user);
//        return ResponseEntity.ok(userDTO);
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<Long> updateUser(@PathVariable(name = "id") final Long id,
//            @RequestBody @Valid final UserDTO userDTO) {
//        userService.update(id, userDTO);
//        return ResponseEntity.ok(id);
//    }
//
//    @DeleteMapping("/{id}")
//    @ApiResponse(responseCode = "204")
//    public ResponseEntity<Void> deleteUser(@PathVariable(name = "id") final Long id) {
//        userService.delete(id);
//        return ResponseEntity.noContent().build();
//    }
//}
