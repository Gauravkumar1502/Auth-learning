package dev.gaurav.dark.repository;

import dev.gaurav.dark.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);

    List<Role> findByActiveTrue();

    List<Role> findByIsDefaultTrue();

    @Query("SELECT r FROM Role r JOIN FETCH r.rolePermissions rp JOIN FETCH rp.permission p " +
            "WHERE r.name = :name AND r.active = true")
    Optional<Role> findByNameWithPermissions(@Param("name") String name);

    List<Role> findByActiveTrueAndIsDefaultTrue();

//    @Query("SELECT r FROM Role r JOIN r.rolePermissions rp JOIN rp.permission p " +
//            "WHERE p.name = :permissionName")
//    List<Role> findByPermissionName(@Param("permissionName") String permissionName);
}
