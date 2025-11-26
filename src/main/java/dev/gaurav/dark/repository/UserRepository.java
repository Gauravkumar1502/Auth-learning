package dev.gaurav.dark.repository;

import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.projection.UserProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u JOIN FETCH u.userRoles ur JOIN FETCH ur.role r " +
            "WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("usernameOrEmail") String username);

    @Query("""
            SELECT u FROM User u
                  LEFT JOIN FETCH u.userRoles ur
                  LEFT JOIN FETCH ur.role r
                  LEFT JOIN FETCH r.rolePermissions rp
                  LEFT JOIN FETCH rp.permission p
                  WHERE u.email = :usernameOrEmail OR u.username = :usernameOrEmail""")
    Optional<User> findByUsernameOrEmailWithRoles(@Param("usernameOrEmail") String usernameOrEmail);

    @Query("SELECT u FROM User u WHERE u.metadata.lastLogin < :date")
    List<User> findInactiveUsersSince(@Param("date") Instant date);

    @Query("SELECT u FROM User u JOIN u.userRoles ur JOIN ur.role r " +
            "WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    Page<UserProjection> findAllBy(Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u WHERE SUBSTRING(u.email, 1, LOCATE('@', u.email) - 1) = :localPart")
    long countUserByLocalPart(@Param("localPart") String localPart);

}
