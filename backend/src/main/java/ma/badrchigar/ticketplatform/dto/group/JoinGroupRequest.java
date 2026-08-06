package ma.badrchigar.ticketplatform.dto.group;

import jakarta.validation.constraints.NotBlank;

public record JoinGroupRequest(@NotBlank String code) {
}
