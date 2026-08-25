package uz.java.tenzorsoft.subscribe_master.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class JwtTokenExpire extends RuntimeException {

    public JwtTokenExpire(String message) {
        super(message);
    }
}
