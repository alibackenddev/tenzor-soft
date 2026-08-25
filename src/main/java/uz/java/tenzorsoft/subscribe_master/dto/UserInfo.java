package uz.java.tenzorsoft.subscribe_master.dto;

import lombok.Builder;

@Builder
public record UserInfo(Long id, String firstName, String lastName,
                       String phone, String email, String role) {
}
