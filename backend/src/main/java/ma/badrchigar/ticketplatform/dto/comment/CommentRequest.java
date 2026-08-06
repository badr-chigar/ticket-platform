package ma.badrchigar.ticketplatform.dto.comment;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(@NotBlank String content) {
}
