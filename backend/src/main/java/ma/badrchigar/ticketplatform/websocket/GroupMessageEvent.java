package ma.badrchigar.ticketplatform.websocket;

import ma.badrchigar.ticketplatform.dto.group.GroupMessageResponse;

public record GroupMessageEvent(
        String type, // MESSAGE, GROUP_DELETED
        GroupMessageResponse message
) {
}
