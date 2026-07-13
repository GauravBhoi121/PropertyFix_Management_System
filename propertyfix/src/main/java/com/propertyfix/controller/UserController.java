package com.propertyfix.controller;

import com.propertyfix.dto.CreateUserReq;
import com.propertyfix.dto.UserDto;
import com.propertyfix.enums.Role;
import com.propertyfix.model.User;
import com.propertyfix.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public List<UserDto> getAll() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/tenants")
    public List<UserDto> getTenants() {
        return userRepository.findByRole(Role.TENANT).stream().map(this::toDto).toList();
    }

    @GetMapping("/technicians")
    public List<UserDto> getTechnicians() {
        return userRepository.findByRole(Role.TECHNICIAN).stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(u -> ResponseEntity.ok(toDto(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/tenants")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> createTenant(@RequestBody CreateUserReq req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.badRequest().body("Email already in use");
        }
        User u = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.TENANT)
                .phone(req.getPhone())
                .propertyId(req.getPropertyId())
                .build();
        return ResponseEntity.ok(toDto(userRepository.save(u)));
    }

    @PostMapping("/technicians")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> createTechnician(@RequestBody CreateUserReq req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.badRequest().body("Email already in use");
        }
        User u = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.TECHNICIAN)
                .phone(req.getPhone())
                .specialty(req.getSpecialty())
                .techStatus(req.getTechStatus() != null ? req.getTechStatus() : "available")
                .build();
        return ResponseEntity.ok(toDto(userRepository.save(u)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CreateUserReq req) {
        return userRepository.findById(id).map(u -> {
            if (req.getName() != null) u.setName(req.getName());
            if (req.getPhone() != null) u.setPhone(req.getPhone());
            if (req.getPropertyId() != null) u.setPropertyId(req.getPropertyId());
            if (req.getSpecialty() != null) u.setSpecialty(req.getSpecialty());
            if (req.getTechStatus() != null) u.setTechStatus(req.getTechStatus());
            if (req.getPassword() != null && !req.getPassword().isBlank()) {
                u.setPassword(passwordEncoder.encode(req.getPassword()));
            }
            return ResponseEntity.ok(toDto(userRepository.save(u)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private UserDto toDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .role(u.getRole().name())
                .phone(u.getPhone())
                .propertyId(u.getPropertyId())
                .specialty(u.getSpecialty())
                .techStatus(u.getTechStatus())
                .build();
    }
}
