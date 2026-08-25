package uz.java.tenzorsoft.subscribe_master.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import uz.java.tenzorsoft.subscribe_master.exceptions.ValidationException;

import java.util.Objects;

@Component
public class SessionUser {


    public static CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails details = (!isAuthenticated()/*Objects.isNull(authentication) || isAnonymous(authentication)*/) ? null : (CustomUserDetails) authentication.getPrincipal();
        if (details == null)
            throw new ValidationException("user.not.found");
        return details;
    }

    private static boolean isAnonymous(Authentication authentication) {
        return Objects.equals(authentication.getPrincipal(), "anonymousUser");
    }

    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (!Objects.isNull(authentication) && !isAnonymous(authentication));
    }

}
