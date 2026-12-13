package com.ecom.User.modal;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_auth_user_id",
                        columnNames = "auth_user_id"
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID of the corresponding AuthUser
     * from AuthMicroservice.
     */
    @Column(
            name = "auth_user_id",
            nullable = false,
            unique = true
    )
    private Long authUserId;

    /**
     * Profile information owned by UserMicroservice.
     */
    @Column(nullable = false)
    private String name;

    private String contactNumber;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime deletedAt;

    private LocalDateTime inActiveAt;

    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY,
            orphanRemoval = true
    )
    private List<Address> address = new ArrayList<>();

    public boolean isSoftDeleted() {
        return inActiveAt != null;
    }

    public boolean isUserDeleted() {
        return deletedAt != null;
    }
}