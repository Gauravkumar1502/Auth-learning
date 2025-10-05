package dev.gaurav.dark.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "PERMISSIONS", uniqueConstraints = {
                @UniqueConstraint(columnNames = {"resource", "action"})
})

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Permission extends BaseEntity {
    @Column(length = 50)
    private String resource;

    @Column(length = 20)
    private String action;

    @Column(length = 255)
    private String description;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    @Builder.Default
    @OneToMany(mappedBy = "permission", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<RolePermission> rolePermissions = new HashSet<>();

    public String getName() {
        return String.format("%s:%s", resource, action);
    }
}
