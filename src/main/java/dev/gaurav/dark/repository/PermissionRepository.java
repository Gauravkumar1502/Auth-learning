package dev.gaurav.dark.repository;

import dev.gaurav.dark.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

//    Optional<Permission> findByName(String name);
//    boolean existsByName(String name);

    List<Permission> findByActiveTrue();

    List<Permission> findByResource(String resource);

    List<Permission> findByAction(String action);

    @Query("SELECT p FROM Permission p WHERE p.resource = :resource AND p.action = :action")
    Optional<Permission> findByResourceAndAction(@Param("resource") String resource,
                                                 @Param("action") String action);
}
