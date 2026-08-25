package uz.java.tenzorsoft.subscribe_master.service.impl;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.java.tenzorsoft.subscribe_master.entity.Permission;
import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.exceptions.CustomNotFoundException;
import uz.java.tenzorsoft.subscribe_master.repository.UserRepository;
import uz.java.tenzorsoft.subscribe_master.util.CustomUserDetails;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomNotFoundException("user.not.found"));
        Set<GrantedAuthority> authorities = new HashSet<>();
        if (Objects.nonNull(user.getRoles()))
            user.getRoles().forEach(role -> {
                authorities.add(authority.apply(role.getAuthority()));
                role.getPermissions().forEach(permission -> {authorities.add(authority.apply(permission.getCode()));});
            });
        return new CustomUserDetails(user, authorities);
    }

    private final static Function<String, SimpleGrantedAuthority> authority = SimpleGrantedAuthority::new;
}
