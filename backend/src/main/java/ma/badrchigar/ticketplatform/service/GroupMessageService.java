package ma.badrchigar.ticketplatform.service;

import ma.badrchigar.ticketplatform.dto.group.GroupMessageResponse;
import ma.badrchigar.ticketplatform.exception.ApiException;
import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.model.GroupMessage;
import ma.badrchigar.ticketplatform.model.User;
import ma.badrchigar.ticketplatform.repository.GroupMessageRepository;
import ma.badrchigar.ticketplatform.websocket.GroupMessageEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class GroupMessageService {

    private final GroupMessageRepository groupMessageRepository;
    private final GroupService groupService;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${app.uploads.dir}")
    private String uploadsDir;

    public GroupMessageService(GroupMessageRepository groupMessageRepository, GroupService groupService,
                                SimpMessagingTemplate messagingTemplate) {
        this.groupMessageRepository = groupMessageRepository;
        this.groupService = groupService;
        this.messagingTemplate = messagingTemplate;
    }

    public List<GroupMessage> list(Long groupId, User user) {
        ChatGroup group = groupService.get(groupId, user);
        return groupMessageRepository.findByGroupOrderByCreatedAtAsc(group);
    }

    @Transactional
    public GroupMessage sendText(Long groupId, String content, User sender) {
        ChatGroup group = groupService.get(groupId, sender);
        GroupMessage message = GroupMessage.builder().group(group).sender(sender).content(content).build();
        message = groupMessageRepository.save(message);
        broadcast(group, message);
        return message;
    }

    @Transactional
    public GroupMessage sendFile(Long groupId, MultipartFile file, User sender) {
        ChatGroup group = groupService.get(groupId, sender);

        try {
            Path groupDir = Path.of(uploadsDir, String.valueOf(group.getId()));
            Files.createDirectories(groupDir);
            String storedName = UUID.randomUUID() + "-" + sanitize(file.getOriginalFilename());
            Path target = groupDir.resolve(storedName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            GroupMessage message = GroupMessage.builder()
                    .group(group)
                    .sender(sender)
                    .attachmentPath(target.toString())
                    .attachmentFilename(file.getOriginalFilename())
                    .build();
            message = groupMessageRepository.save(message);
            broadcast(group, message);
            return message;
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Echec de l'envoi du fichier");
        }
    }

    public AttachmentDownload downloadAttachment(Long groupId, Long messageId, User user) {
        ChatGroup group = groupService.get(groupId, user);
        GroupMessage message = groupMessageRepository.findById(messageId)
                .filter(m -> m.getGroup().getId().equals(group.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Message introuvable"));

        if (message.getAttachmentPath() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Ce message n'a pas de piece jointe");
        }

        try {
            InputStream stream = Files.newInputStream(Path.of(message.getAttachmentPath()));
            return new AttachmentDownload(stream, message.getAttachmentFilename());
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Fichier introuvable (peut-etre deja supprime)");
        }
    }

    private void broadcast(ChatGroup group, GroupMessage message) {
        messagingTemplate.convertAndSend(
                "/topic/groups/" + group.getId(),
                new GroupMessageEvent("MESSAGE", GroupMessageResponse.from(message))
        );
    }

    private String sanitize(String filename) {
        if (filename == null) {
            return "fichier";
        }
        return filename.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public record AttachmentDownload(InputStream stream, String filename) {
    }
}
