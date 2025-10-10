package dev.gaurav.dark.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "USER_PROFILE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Builder.Default
    @Column(name = "middle_name", length = 50)
    private String middleName = "";

    @Column(name = "last_name", length = 50)
    private String lastName;
}
