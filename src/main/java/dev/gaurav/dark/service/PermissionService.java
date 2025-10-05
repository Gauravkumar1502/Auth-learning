package dev.gaurav.dark.service;

import dev.gaurav.dark.entity.Permission;
import dev.gaurav.dark.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PermissionService {

    private final PermissionRepository permissionRepository;

//    public Permission createPermission(String name, String description, String resource, String action) {
//        if (permissionRepository.existsByName(name)) {
//            throw new IllegalArgumentException("Permission already exists: " + name);
//        }
//
//        Permission permission = Permission.builder()
//                .description(description)
//                .resource(resource)
//                .action(action)
//                .active(true)
//                .build();
//
//        Permission savedPermission = permissionRepository.save(permission);
//        log.info("Created new permission: {} :: {}", resource, action);
//        return savedPermission;
//    }

//    @Transactional(readOnly = true)
//    public Optional<Permission> findByName(String name) {
//        return permissionRepository.findByName(name);
//    }

    @Transactional(readOnly = true)
    public List<Permission> findAllActive() {
        return permissionRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Permission> findByResource(String resource) {
        return permissionRepository.findByResource(resource);
    }

    @Transactional(readOnly = true)
    public Optional<Permission> findByResourceAndAction(String resource, String action) {
        return permissionRepository.findByResourceAndAction(resource, action);
    }

    public Permission updatePermission(UUID permissionId, String description, Boolean active) {
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found"));

        if (description != null) {
            permission.setDescription(description);
        }

        if (active != null) {
            permission.setActive(active);
        }

        return permissionRepository.save(permission);
    }

    public void deletePermission(UUID permissionId) {
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found"));

        permissionRepository.delete(permission);
        log.info("Deleted permission: {} :: {}", permission.getResource(), permission.getAction());
    }
}