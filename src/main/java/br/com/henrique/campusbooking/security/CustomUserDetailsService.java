package br.com.henrique.campusbooking.security;

import br.com.henrique.campusbooking.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;
    @Override public UserDetails loadUserByUsername(String username) { return users.findByEmailIgnoreCase(username).map(UserPrincipal::from).orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado")); }
}
