package dev.gaurav.dark.service;

import dev.gaurav.dark.entity.Permission;
import dev.gaurav.dark.entity.Role;
import dev.gaurav.dark.repository.PermissionRepository;
import dev.gaurav.dark.repository.RoleRepository;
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
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public Role createRole(String name, String description, boolean isDefault) {
        if (roleRepository.existsByName(name)) {
            throw new IllegalArgumentException("Role already exists: " + name);
        }

        Role role = Role.builder()
                .name(name.toUpperCase())
                .description(description)
                .active(true)
                .isDefault(isDefault)
                .build();

        Role savedRole = roleRepository.save(role);
        log.info("Created new role: {}", savedRole.getName());
        return savedRole;
    }

    @Transactional(readOnly = true)
    public Optional<Role> findByName(String name) {
        return roleRepository.findByName(name);
    }

    @Transactional(readOnly = true)
    public List<Role> findAllActive() {
        return roleRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Role> findDefaultRoles() {
        return roleRepository.findByIsDefaultTrue();
    }

//    public Role assignPermission(UUID roleId, String permissionName) {
//        Role role = roleRepository.findById(roleId)
//                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
//
//        Permission permission = permissionRepository.findByName(permissionName)
//                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + permissionName));
//
//        role.addPermission(permission);
//        return roleRepository.save(role);
//    }

    public Role assignPermission(UUID roleId, Permission permission) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
        role.addPermission(permission);
        return roleRepository.save(role);
    }

//    public Role removePermission(UUID roleId, String permissionName) {
//        Role role = roleRepository.findById(roleId)
//                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
//
//        Permission permission = permissionRepository.findByName(permissionName)
//                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + permissionName));
//
//        role.removePermission(permission);
//        return roleRepository.save(role);
//    }

    public Role updateRole(UUID roleId, String description, Boolean active) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (description != null) {
            role.setDescription(description);
        }

        if (active != null) {
            role.setActive(active);
        }

        return roleRepository.save(role);
    }

    public void deleteRole(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (role.getIsDefault()) {
            throw new IllegalArgumentException("Cannot delete default role");
        }

        roleRepository.delete(role);
        log.info("Deleted role: {}", role.getName());
    }

    @Transactional(readOnly = true)
    public Role getRoleWithPermissions(String roleName) {
        return roleRepository.findByNameWithPermissions(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleName));
    }
}
