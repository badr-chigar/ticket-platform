package ma.badrchigar.ticketplatform.dto.group;

import ma.badrchigar.ticketplatform.model.ChatGroup;

import java.time.Instant;

public record GroupResponse(
        Long id,
        String name,
        String inviteCode,
        Long createdById,
        String createdByDisplayName,
        boolean isOwner,
        Instant createdAt
) {
    public static GroupResponse from(ChatGroup g, boolean isOwner) {
        return new GroupResponse(
                g.getId(),
                g.getName(),
                g.getInviteCode(),
                g.getCreatedBy().getId(),
                g.getCreatedBy().displayTag(),
                isOwner,
                g.getCreatedAt()
        );
    }
}
