package com.propertyfix.controller;

import com.propertyfix.dto.CreatePropertyReq;
import com.propertyfix.dto.PropertyDto;
import com.propertyfix.model.Property;
import com.propertyfix.model.User;
import com.propertyfix.repository.PropertyRepository;
import com.propertyfix.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<PropertyDto> getAll() {
        return propertyRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyDto> getById(@PathVariable Long id) {
        return propertyRepository.findById(id)
                .map(p -> ResponseEntity.ok(toDto(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<PropertyDto> create(@RequestBody CreatePropertyReq req) {
        Property p = Property.builder()
                .name(req.getName())
                .address(req.getAddress())
                .type(req.getType())
                .status(req.getStatus() != null ? req.getStatus() : "vacant")
                .units(req.getUnits())
                .description(req.getDescription())
                .tenantId(req.getTenantId())
                .build();
        return ResponseEntity.ok(toDto(propertyRepository.save(p)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<PropertyDto> update(@PathVariable Long id, @RequestBody CreatePropertyReq req) {
        return propertyRepository.findById(id).map(p -> {
            if (req.getName() != null) p.setName(req.getName());
            if (req.getAddress() != null) p.setAddress(req.getAddress());
            if (req.getType() != null) p.setType(req.getType());
            if (req.getStatus() != null) p.setStatus(req.getStatus());
            if (req.getUnits() != null) p.setUnits(req.getUnits());
            if (req.getDescription() != null) p.setDescription(req.getDescription());
            if (req.getTenantId() != null) p.setTenantId(req.getTenantId());
            return ResponseEntity.ok(toDto(propertyRepository.save(p)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!propertyRepository.existsById(id)) return ResponseEntity.notFound().build();
        propertyRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private PropertyDto toDto(Property p) {
        String tenantName = null;
        if (p.getTenantId() != null) {
            tenantName = userRepository.findById(p.getTenantId())
                    .map(User::getName).orElse(null);
        }
        return PropertyDto.builder()
                .id(p.getId())
                .name(p.getName())
                .address(p.getAddress())
                .type(p.getType())
                .status(p.getStatus())
                .units(p.getUnits())
                .description(p.getDescription())
                .tenantId(p.getTenantId())
                .tenantName(tenantName)
                .build();
    }
}
