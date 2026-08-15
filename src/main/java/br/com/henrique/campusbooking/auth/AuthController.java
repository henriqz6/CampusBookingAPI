package br.com.henrique.campusbooking.auth;

import br.com.henrique.campusbooking.common.ConflictException;
import br.com.henrique.campusbooking.security.*;
import br.com.henrique.campusbooking.user.*;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth") @RequiredArgsConstructor @SecurityRequirements
public class AuthController {
    private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager authentication; private final JwtService jwt;
    public record RegisterRequest(@NotBlank @Size(max=120) @Schema(example="Henrique Aluno") String name, @NotBlank @Email @Schema(example="henrique@campus.edu") String email, @NotBlank @Size(min=8,max=72) @Schema(example="Campus123!", format="password") String password) {}
    public record LoginRequest(@NotBlank @Email @Schema(example="aluno@campus.demo") String email, @NotBlank @Schema(example="Campus123!", format="password") String password) {}
    public record AuthResponse(String token, String type, long expiresIn, Long userId, String name, String email, Role role) {}
    @PostMapping("/register") public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        if (users.existsByEmailIgnoreCase(request.email())) throw new ConflictException("EMAIL_ALREADY_EXISTS", "Já existe uma conta com este e-mail");
        AppUser user = new AppUser(); user.setName(request.name().trim()); user.setEmail(request.email().trim().toLowerCase()); user.setPasswordHash(encoder.encode(request.password())); user.setRole(Role.STUDENT); users.save(user);
        UserPrincipal principal = UserPrincipal.from(user); return ResponseEntity.status(HttpStatus.CREATED).body(response(principal));
    }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication result = authentication.authenticate(new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        return response((UserPrincipal) result.getPrincipal());
    }
    private AuthResponse response(UserPrincipal principal) { return new AuthResponse(jwt.generate(principal), "Bearer", jwt.expiresInSeconds(), principal.id(), principal.name(), principal.username(), principal.role()); }
}
