package uz.java.tenzorsoft.subscribe_master.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import uz.java.tenzorsoft.subscribe_master.entity.RefreshToken;
import uz.java.tenzorsoft.subscribe_master.util.JwtUtil;

import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class JwtTokenService {
    private final JwtUtil jwtUtil;

    @Value("${jwt.token.secret}")
    private String tokenSecret;

    public Boolean isAccessValid(String token) {
        return jwtUtil.accessTokenValid(token, getTokenSecret());
    }

    public void isRefreshValid(String token) {
        jwtUtil.refreshTokenValid(token, getTokenSecret());
    }

    public String generateToken(@NonNull String subject) {
        return jwtUtil.access(new HashMap<>(), subject, getTokenSecret());
    }

    public RefreshToken generateRefreshToken(@NonNull String subject) {
        return jwtUtil.generateRefreshToken(new HashMap<>(), subject, getTokenSecret());
    }

    public String updateRefreshToken(@NonNull RefreshToken subject) {
        return jwtUtil.updateRefreshToken(new HashMap<>(), subject, getTokenSecret());
    }

    public String subject(String token) {
        return jwtUtil.getSubject(token, getTokenSecret());
    }

    private String getTokenSecret() {
        return tokenSecret;
    }
}
