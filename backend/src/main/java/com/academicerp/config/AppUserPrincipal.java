package com.academicerp.config;

import com.academicerp.entity.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The logged-in user, stored in the HTTP session after a successful Google login.
 * Controllers receive it with @AuthenticationPrincipal.
 *
 * The role comes from OUR database (users.role), never from Google or the browser.
 */
public class AppUserPrincipal implements OAuth2User, Serializable {

    private final Long userId;
    private final String email;
    private final String fullName;
    private final Role role;
    private final Map<String, Object> attributes;

    public AppUserPrincipal(Long userId, String email, String fullName, Role role, Map<String, Object> googleAttributes) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.attributes = new HashMap<>(googleAttributes);
    }

    /** Spring Security checks these for hasRole("ADMIN") / hasRole("STUDENT"). */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
        return authorities;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    /** The unique name of the principal: we use the email address. */
    @Override
    public String getName() {
        return email;
    }

    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
}
