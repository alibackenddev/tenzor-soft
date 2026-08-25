package uz.java.tenzorsoft.subscribe_master.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import uz.java.tenzorsoft.subscribe_master.dto.ApiResponse;

import java.io.IOException;

@Component
@Slf4j
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final JsonMapper objectMapper;

    public CustomAuthenticationEntryPoint(JsonMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        log.error(
                "Authentication required. type={}, message={}",
                authException.getClass().getName(),
                authException.getMessage(),
                authException
        );
        ApiResponse<Object> error = ApiResponse.error(
                HttpStatus.UNAUTHORIZED.value(),
                authException.getMessage(),
                request.getRequestURI()
        );
        response.setStatus(error.getStatus());
        ServletOutputStream outputStream = response.getOutputStream();
        objectMapper.writeValue(outputStream, error);
    }
}
