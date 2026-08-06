package ma.badrchigar.ticketplatform.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record VerifyOtpRequest(
        @NotBlank String email,
        @NotBlank String code
) {
}
