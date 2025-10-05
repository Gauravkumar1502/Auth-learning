package dev.gaurav.dark.entity;

import dev.gaurav.dark.enums.ProviderTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "PROVIDERS", indexes = {
        @Index(name = "idx_provider_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Provider extends BaseEntity {
    @Column(nullable = false, unique = true)
    @Enumerated(EnumType.STRING)
    private ProviderTypeEnum name;

    public Provider deepClone() {
        return Provider.builder()
                .name(this.name)
                .build();
    }
}
