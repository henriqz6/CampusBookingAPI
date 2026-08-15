package br.com.henrique.campusbooking.user;

import br.com.henrique.campusbooking.common.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;

@RestController @RequestMapping("/api/v1/users") @RequiredArgsConstructor @PreAuthorize("hasRole('ADMIN')")
public class UserAdminController {
    private final UserRepository users;
    public record UserResponse(Long id, String name, String email, Role role, boolean active, Instant createdAt) { static UserResponse of(AppUser u) { return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.isActive(), u.getCreatedAt()); } }
    public record UpdateUserRequest(@NotNull Role role, @NotNull Boolean active) {}
    @GetMapping public Page<UserResponse> list(@RequestParam(defaultValue="") String search, @PageableDefault(size=20, sort="name") Pageable pageable) { Page<AppUser> page = search.isBlank() ? users.findAll(pageable) : users.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(search, search, pageable); return page.map(UserResponse::of); }
    @PatchMapping("/{id}") public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) { AppUser user = users.findById(id).orElseThrow(() -> new NotFoundException("USER_NOT_FOUND", "Usuário não encontrado")); user.setRole(request.role()); user.setActive(request.active()); return UserResponse.of(users.save(user)); }
}
