package uz.java.tenzorsoft.subscribe_master.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import uz.java.tenzorsoft.subscribe_master.entity.Permission;
import uz.java.tenzorsoft.subscribe_master.entity.Role;
import uz.java.tenzorsoft.subscribe_master.entity.User;

import java.util.Collection;
import java.util.Set;

@AllArgsConstructor
@Setter
@ToString
@Getter
public class CustomUserDetails implements UserDetails {


    private final User user;

    private final Set<GrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        for (Role role : user.getRoles()) {
            for (Permission permission : role.getPermissions()) {
                authorities.add(new SimpleGrantedAuthority(permission.getCode()));
            }
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    public Long getUserId() {
        return user.getId();
    }
}
