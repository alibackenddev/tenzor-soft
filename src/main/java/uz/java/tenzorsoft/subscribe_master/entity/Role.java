package uz.java.tenzorsoft.subscribe_master.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.Set;

@Getter
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {

    private String name;

    @Column(unique = true)
    private String code;

    @ManyToMany
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions;

    public String getAuthority() {

        return "ROLE_" + this.code;
    }

}
