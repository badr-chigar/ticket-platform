package ma.badrchigar.ticketplatform.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record ResendOtpRequest(@NotBlank String email) {
}
