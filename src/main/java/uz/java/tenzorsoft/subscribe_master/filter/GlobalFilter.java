package uz.java.tenzorsoft.subscribe_master.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import uz.java.tenzorsoft.subscribe_master.exceptions.GenericRuntimeException;
import uz.java.tenzorsoft.subscribe_master.exceptions.JwtTokenExpire;
import uz.java.tenzorsoft.subscribe_master.exceptions.JwtTokenInvalid;
import uz.java.tenzorsoft.subscribe_master.service.impl.CustomUserDetailsService;
import uz.java.tenzorsoft.subscribe_master.service.impl.JwtTokenService;
import uz.java.tenzorsoft.subscribe_master.util.ApiConstants;
import uz.java.tenzorsoft.subscribe_master.util.CustomUserDetails;

import java.io.IOException;

import static uz.java.tenzorsoft.subscribe_master.config.SecurityConfig.AUTH_WHITELIST;


@Component
@Slf4j
public class GlobalFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;
    private final CustomUserDetailsService userDetailsService;

    private final HandlerExceptionResolver resolver;

    public GlobalFilter(JwtTokenService jwtTokenService,
                        CustomUserDetailsService userDetailsService, @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.jwtTokenService = jwtTokenService;
        this.userDetailsService = userDetailsService;
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException, JwtTokenInvalid, JwtTokenExpire {
        String authorization = request.getHeader("Authorization");
        String requestURI = request.getRequestURI();
        if (authorization == null || !authorization.startsWith("Bearer ") || authorization.isBlank()) {
            doFilter(request, response, filterChain);
            return;
        }

        if (!isOpenPath(requestURI) && authorization != null) {
            try {
                String token = getTokenFromRequest(request);
                log.info("token: {}", token);
                if (jwtTokenService.isAccessValid(token)) {
                    String username = jwtTokenService.subject(token);
                    CustomUserDetails customUserDetails = userDetailsService
                            .loadUserByUsername(username);
                    authenticate(request, customUserDetails);
                    log.info("User authenticated by id: {}", customUserDetails.getUserId());
                } else {
                    throw new GenericRuntimeException("Invalid token");
                }
            } catch (GenericRuntimeException | JwtTokenExpire | JwtTokenInvalid | AuthenticationException e) {
                resolver.resolveException(request, response, null, e);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(HttpServletRequest request, CustomUserDetails userDetails) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());
        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(ApiConstants.HEADER);
        if (!StringUtils.hasText(bearerToken) || !bearerToken.startsWith("Bearer ")) {
            throw new JwtTokenInvalid("Invalid Authorization header");
        }
        return bearerToken.trim().substring(7);
    }

    private boolean isOpenPath(String currentPath) {
        for (String path : AUTH_WHITELIST) {
            if (currentPath.contains(path)) {
                return true;
            }
        }
        return false;
    }
}
