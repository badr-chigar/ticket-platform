package ma.badrchigar.ticketplatform.dto.comment;

import ma.badrchigar.ticketplatform.model.Comment;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long ticketId,
        String authorUsername,
        String content,
        Instant createdAt
) {
    public static CommentResponse from(Comment c) {
        return new CommentResponse(
                c.getId(),
                c.getTicket().getId(),
                c.getAuthor().getUsername(),
                c.getContent(),
                c.getCreatedAt()
        );
    }
}
