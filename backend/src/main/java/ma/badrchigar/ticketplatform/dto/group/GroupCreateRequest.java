package ma.badrchigar.ticketplatform.dto.group;

import jakarta.validation.constraints.NotBlank;

public record GroupCreateRequest(@NotBlank String name) {
}
