package uz.java.tenzorsoft.subscribe_master.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;

import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "users")
public class User extends BaseEntity {

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_channel", nullable = false)
    private NotificationChannel preferredChannel = NotificationChannel.EMAIL;

    @OneToMany(mappedBy = "user")
    private List<Subscription> subscription;

    @ManyToMany
    @JoinTable(
            name = "user_roles",
            joinColumns = {@JoinColumn(name = "user_id", referencedColumnName = "id")},
            inverseJoinColumns = {@JoinColumn(name = "role_id", referencedColumnName = "id")
            })
    private Set<Role> roles;
}
