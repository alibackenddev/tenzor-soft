package uz.java.tenzorsoft.subscribe_master.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import uz.java.tenzorsoft.subscribe_master.dto.ApiResponse;

import java.io.IOException;

@Slf4j
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {
    private final JsonMapper objectMapper;

    public CustomAccessDeniedHandler(JsonMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        log.info(":::::::::::::::ACCESS DENIED EXCEPTION::::::::::::::::::::;");
        ApiResponse<Object> error = ApiResponse.error(
                HttpStatus.FORBIDDEN.value(),
                accessDeniedException.getMessage(),
                request.getRequestURI()
        );
        response.setStatus(HttpStatus.FORBIDDEN.value());
        ServletOutputStream outputStream = response.getOutputStream();
        objectMapper.writeValue(outputStream, error);
    }
}
