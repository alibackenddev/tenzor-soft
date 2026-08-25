package uz.java.tenzorsoft.subscribe_master.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.java.tenzorsoft.subscribe_master.dto.AuthResponse;
import uz.java.tenzorsoft.subscribe_master.dto.AuthUser;
import uz.java.tenzorsoft.subscribe_master.dto.UserInfo;
import uz.java.tenzorsoft.subscribe_master.entity.RefreshToken;
import uz.java.tenzorsoft.subscribe_master.entity.Role;
import uz.java.tenzorsoft.subscribe_master.entity.User;
import uz.java.tenzorsoft.subscribe_master.exceptions.CustomNotFoundException;
import uz.java.tenzorsoft.subscribe_master.exceptions.JwtTokenExpire;
import uz.java.tenzorsoft.subscribe_master.exceptions.ValidationException;
import uz.java.tenzorsoft.subscribe_master.mapper.UserMapper;
import uz.java.tenzorsoft.subscribe_master.repository.RefreshTokenRepository;
import uz.java.tenzorsoft.subscribe_master.repository.RoleRepository;
import uz.java.tenzorsoft.subscribe_master.repository.UserRepository;
import uz.java.tenzorsoft.subscribe_master.util.CustomUserDetails;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, RoleRepository roleRepository, AuthenticationManager authenticationManager, JwtTokenService jwtTokenService, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public void register(AuthUser dto) {

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ValidationException("username.already.exists");
        }

        if (userRepository.existsByEmail(dto.getEmail()))
            throw new ValidationException("email.already.exists");

        User user = userMapper.toUser(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        Set<Role> roles = new HashSet<>();
        Role role = roleRepository.findByCode("USER").orElseThrow(() -> new CustomNotFoundException("role.not.found"));

        roles.add(role);
        user.setRoles(roles);
        userRepository.save(user);
    }

    @Transactional
    public AuthResponse login(String username, String password) {

        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(username, password);
        Authentication authenticate = authenticationManager.authenticate(authenticationToken);

        CustomUserDetails customUserDetails = (CustomUserDetails) authenticate.getPrincipal();
        User user = customUserDetails.getUser();
        System.out.println("user = " + user);
        String accessToken = jwtTokenService.generateToken(user.getUsername());
        RefreshToken refreshToken = jwtTokenService.generateRefreshToken(user.getUsername());

        refreshTokenRepository.revoke(user.getId());
        refreshToken.setUserId(user.getId());
        refreshToken.setFamilyId(UUID.randomUUID());
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        RefreshToken oldToken = refreshTokenRepository
                .findByToken(refreshToken)
                .orElseThrow(() -> new CustomNotFoundException("refreshToken.not.found"));

        if (oldToken.isRevoked())
            throw new JwtTokenExpire("Refresh token already revoked, please go to the login api");

        jwtTokenService.isRefreshValid(refreshToken);

        String subject = jwtTokenService.subject(refreshToken);

        User user = userRepository.findByUsername(subject)
                .orElseThrow(() -> new CustomNotFoundException("user.not.found"));


        String newRefreshToken = jwtTokenService.updateRefreshToken(oldToken);
        String newAccessToken = jwtTokenService.generateToken(user.getUsername());
        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);

        RefreshToken newToken = RefreshToken.builder()
                .token(newRefreshToken)
                .revoked(false)
                .userId(oldToken.getUserId())
                .expiryDate(oldToken.getExpiryDate())
                .familyId(oldToken.getFamilyId())
                .build();
        refreshTokenRepository.save(newToken);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    @Transactional(readOnly = true)
    public UserInfo getCurrentUser() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();

        User user = principal.getUser();

        if (user == null)
            return UserInfo.builder().build();

        return UserInfo.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(principal.getAuthorities().toString())
                .build();
    }
}
