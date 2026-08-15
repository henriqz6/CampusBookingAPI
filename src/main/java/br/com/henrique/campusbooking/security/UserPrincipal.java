package br.com.henrique.campusbooking.security;

import br.com.henrique.campusbooking.user.*;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public record UserPrincipal(Long id, String name, String username, String password, Role role, boolean enabled) implements UserDetails {
    public static UserPrincipal from(AppUser user) { return new UserPrincipal(user.getId(), user.getName(), user.getEmail(), user.getPasswordHash(), user.getRole(), user.isActive()); }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_" + role.name())); }
    @Override public String getUsername() { return username; }
    @Override public String getPassword() { return password; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return enabled; }
}
