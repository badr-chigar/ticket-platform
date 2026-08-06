package ma.badrchigar.ticketplatform.dto.account;

import ma.badrchigar.ticketplatform.model.Role;

import java.time.Instant;

public record AccountInfo(
        Long userId,
        String username,
        String tag,
        Role role,
        boolean emailVerified,
        Instant expiresAt
) {
}
