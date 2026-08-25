package uz.java.tenzorsoft.subscribe_master;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import uz.java.tenzorsoft.subscribe_master.exceptions.*;

import java.util.*;
import java.util.function.BiFunction;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomNotFoundException.class)
    public ResponseEntity<Object> handleCustomNotFoundException(CustomNotFoundException ex) {
        log.info("::::::::::::::::CustomNotFoundException:::::::::::::::::");
        String message = ex.getMessage();
        return new ResponseEntity<>(Map.of("message", message), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolationException(ConstraintViolationException ex, HttpServletRequest request) {
        log.info("::::::::::::::::ConstraintViolationException:::::::::::::");
        Map<String, List<String>> map = new HashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String message = violation.getMessage();
            String field = violation.getPropertyPath().toString();
            map.compute(field, (BiFunction<String, List<String>, List<String>>) (s, strings) -> {
                if (strings == null)
                    strings = new ArrayList<>();
                strings.add(message);
                return strings;
            });
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                "error-message", map,
                "error-uri",request.getRequestURI(),
                "error-code", HttpStatus.BAD_REQUEST.value()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Object> handleValidationException(ValidationException ex) {
        log.info("::::::::::::::ValidationException::::::::::::::::::::::");
        String message = ex.getMessage();
        System.out.println("message = " + message);
        return new ResponseEntity<>(Map.of("message", message), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(GenericRuntimeException.class)
    public ResponseEntity<Object> handleGenericRuntimeException(GenericRuntimeException ex) {
        String message = ex.getMessage();
        log.info("::::::::::::::GenericRuntimeException exception handler:::::::::::::::::");
        return new ResponseEntity<>(Map.of(
                "message",
                message),
                HttpStatus.NOT_FOUND/*INTERNAL_SERVER_ERROR*/);
    }

    @ExceptionHandler({Exception.class, Throwable.class})
    public ResponseEntity<?> handleException(final Exception e) {
        log.info(" ::::::::::::::::::::::: Exception handle in JHere ::::::::::::::::::");
        String message = e.getMessage();
        e.printStackTrace();
        System.out.println("message = " + message);
        return new ResponseEntity<>(Map.of("message", message), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler({AuthorizationDeniedException.class})
    public ResponseEntity<Object> handleAccessDeniedException(AuthorizationDeniedException ex, HttpServletRequest request) {
        log.info("::::::::::::::::::: Global exception handler catch :::::::::::::::");
        return new ResponseEntity<>(Map.of(
                "error-status", HttpStatus.FORBIDDEN.value(),
                "error-message", ex.getMessage(),
                "request-uri", request.getRequestURI()
        ), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(AuthenticationException ex) {
        log.info(":::::::::::::::::::::Authentication Exception ::::::::::::::::::");
        String message = ex.getMessage();
        return new ResponseEntity<>(Map.of("message", message), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidatedError(final MethodArgumentNotValidException ex) {

        log.info("::::::::::::::MethodArgumentNotValidException::::::::::::::::::::::");
        List<FieldError> fieldErrors = ex.getFieldErrors();
        Map<String, List<String>> errors = new HashMap<>();
        for (FieldError fieldError : fieldErrors) {
            String field = fieldError.getField();
            String defaultMessage = fieldError.getDefaultMessage();

            errors.compute(field, new BiFunction<String, List<String>, List<String>>() {
                @Override
                public List<String> apply(String s, List<String> strings) {
                    if (strings == null) {
                        strings = new ArrayList<>();
                    }
                    strings.add(defaultMessage);
                    return strings;
                }
            });
        }
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({JwtTokenExpire.class})
    public ResponseEntity<Object> handleJwtExpireException(JwtTokenExpire ex) {
        log.info(":::::::::::::::::Jwt expire handle::::::::::::::::::::::::");
        return new ResponseEntity<>(
                Map.of(
                        "exception-message", ex.getMessage(),
                        "error-code", HttpStatus.UNAUTHORIZED),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler({JwtTokenInvalid.class})
    public ResponseEntity<Object> handleJwtInvalidException(JwtTokenInvalid ex) {
        log.info("::::::::::::::::::Jwt token Invalid exception ::::::::::::::::::::::");
        return new ResponseEntity<>(
                Map.of(
                        "exception-message", ex.getMessage(),
                        "error-code", HttpStatus.BAD_REQUEST),
                HttpStatus.BAD_REQUEST);
    }
}
