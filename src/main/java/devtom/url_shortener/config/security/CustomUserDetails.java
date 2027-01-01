package devtom.url_shortener.config.security;

import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.persistence.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class CustomUserDetails implements UserDetails {

    private static final String ROLE_PREFIX = "ROLE_";

    private final Long id;
    private final String email;
    private final String password;
    private final boolean enabled;
    private final Set<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.enabled = user.isEnabled();

        Set<GrantedAuthority> resolvedAuthorities = new HashSet<>();
        user.getRoles().forEach(role -> {
            if (!AppStatus.ACTIVE.getAppStatus().equals(role.getStatus())) {
                return;
            }

            resolvedAuthorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + role.getName()));
            role.getPrivileges().forEach(privilege -> {
                if (AppStatus.ACTIVE.getAppStatus().equals(privilege.getStatus())) {
                    resolvedAuthorities.add(privilege);
                }
            });
        });
        this.authorities = Set.copyOf(resolvedAuthorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
