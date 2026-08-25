package uz.java.tenzorsoft.subscribe_master.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.NonNull;
import org.springframework.stereotype.Component;
import uz.java.tenzorsoft.subscribe_master.entity.RefreshToken;
import uz.java.tenzorsoft.subscribe_master.exceptions.JwtTokenExpire;
import uz.java.tenzorsoft.subscribe_master.exceptions.JwtTokenInvalid;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

@Component(value = "jwtUtil")
public class JwtUtil {


    public String access(Map<String, Object> extraClaims, @NonNull final String subject, @NonNull final String secret) {
        Instant now = Instant.now(Clock.systemDefaultZone());
        extraClaims.put("type", "ACCESS");
        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                .signWith(getSignInKey(secret))
                .compact();
    }

    public RefreshToken generateRefreshToken(Map<String, Object> extraClaims, @NonNull final String subject, @NonNull final String secret) {
        Instant now = Instant.now(Clock.systemDefaultZone());
        extraClaims.put("type", "REFRESH");
        Instant ins = Instant.now().plus(10, ChronoUnit.MINUTES);
        String refreshToken = Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(ins))
                .signWith(getSignInKey(secret))
                .compact();

        return RefreshToken.builder()
                .revoked(false)
                .token(refreshToken)
                .expiryDate(ins)
                .build();
    }

    public String updateRefreshToken(Map<String, Object> extraClaims, @NonNull final RefreshToken refreshToken, @NonNull final String secret) {
        Instant now = Instant.now(Clock.systemDefaultZone());
        extraClaims.put("type", "REFRESH");
        String token = refreshToken.getToken();
        String subject = getSubject(token, secret);
        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(refreshToken.getExpiryDate()))
                .signWith(getSignInKey(secret))
                .compact();
    }

    public void refreshTokenValid(String token, String secret) throws JwtTokenInvalid, JwtTokenExpire {
        try {
            Claims claims = getClaimsFromToken(token, secret);
            String type = (String) claims.get("type");
            if (!type.equals("REFRESH")) {
                throw new JwtTokenInvalid("jwt.refresh.token.invalid");
            }
        } catch (ExpiredJwtException e) {
            throw new JwtTokenExpire("Refresh Token has expired");
        } catch (JwtException e) {
            throw new JwtTokenInvalid("Invalid refresh token");
        }
    }

    public boolean accessTokenValid(String token, String secret) throws JwtTokenInvalid, JwtTokenExpire {
        try {
            Claims claims = getClaimsFromToken(token, secret);
            String type = (String) claims.get("type");
            if (!type.equals("ACCESS")) {
                throw new JwtTokenInvalid("Access token required");
            }
            return true;
        } catch (ExpiredJwtException e) {
            throw new JwtTokenExpire("Access token has expired");
        } catch (JwtException e) {
            throw new JwtTokenInvalid("Invalid access token");
        }
    }


    private SecretKey getSignInKey(String secret) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        System.out.println("base64-keyBytes = " + keyBytes);
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        System.out.println("string-keyBytes = " + bytes);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String getSubject(String token, String tokenSecret) {
        return getClaimsFromToken(token, tokenSecret).getSubject();
    }

    private Claims getClaimsFromToken(String token, String secret) throws JwtTokenInvalid, JwtTokenExpire {

        return Jwts
                .parser()
                .verifyWith(getSignInKey(secret))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}