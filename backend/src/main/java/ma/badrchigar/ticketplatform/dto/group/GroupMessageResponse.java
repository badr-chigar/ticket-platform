package ma.badrchigar.ticketplatform.dto.group;

import ma.badrchigar.ticketplatform.model.GroupMessage;

import java.time.Instant;

public record GroupMessageResponse(
        Long id,
        Long groupId,
        Long senderId,
        String senderDisplayName,
        String content,
        boolean hasAttachment,
        String attachmentFilename,
        Instant createdAt
) {
    public static GroupMessageResponse from(GroupMessage m) {
        return new GroupMessageResponse(
                m.getId(),
                m.getGroup().getId(),
                m.getSender().getId(),
                m.getSender().displayTag(),
                m.getContent(),
                m.getAttachmentPath() != null,
                m.getAttachmentFilename(),
                m.getCreatedAt()
        );
    }
}
