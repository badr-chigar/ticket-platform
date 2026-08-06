package ma.badrchigar.ticketplatform.dto.auth;

import ma.badrchigar.ticketplatform.model.Role;

import java.time.Instant;

public record AuthResponse(
        String token,
        Long userId,
        String username,
        String tag,
        Role role,
        Instant expiresAt
) {
}
