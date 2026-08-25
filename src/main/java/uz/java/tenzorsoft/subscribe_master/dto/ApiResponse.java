package uz.java.tenzorsoft.subscribe_master.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import org.springframework.http.HttpStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class ApiResponse<T> implements Serializable {
    private T data;
    private String message;
    private String uri;
    private boolean success;
    private int status;
    private T errors;
    private LocalDateTime timestamp;

    public static <T> ApiResponse<T> ok(T data, String message) {
        return ApiResponse.<T>builder()
                .data(data)
                .message(message)
                .status(HttpStatus.OK.value())
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> noContent(T data, String message) {
        return ApiResponse.<T>builder()
                .data(data)
                .message(message)
                .status(HttpStatus.NO_CONTENT.value())
                .success(true)
                .build();
    }

    public static <T> ApiResponse<T> created(T data, String message) {
        return ApiResponse.<T>builder()
                .data(data)
                .message(message)
                .status(HttpStatus.CREATED.value())
                .success(true)
                .build();
    }

    public static <T> ApiResponse<T> error(int status, String message, String uri) {
        return ApiResponse.<T>builder()
                .success(false)
                .status(status)
                .message(message)
                .uri(uri)
                .build();
    }


}
