package uz.java.tenzorsoft.subscribe_master.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import uz.java.tenzorsoft.subscribe_master.annotation.ValidEnum;
import uz.java.tenzorsoft.subscribe_master.enums.NotificationChannel;

public class AuthUser {


    private String firstName;

    private String lastName;

    @NotBlank
    @Pattern(regexp = "^([a-zA-Z@$_<>^&-]{4,})(@gmail|@email)\\.(\\w{2,4})$", message = "email.not.valid")
    private String email;

    @NotBlank
    private String username;

    @NotBlank(message = "password.must.not.be.blank")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$&<>])[a-zA-Z0-9!@#$&<>]{8,30}$", message = "password.not.strong")
    private String password;

    @NotNull
    @ValidEnum(enumClass = NotificationChannel.class)
    private NotificationChannel preferredChannel;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public NotificationChannel getPreferredChannel() {
        return preferredChannel;
    }

    public void setPreferredChannel(NotificationChannel preferredChannel) {
        this.preferredChannel = preferredChannel;
    }
}
