package ma.badrchigar.ticketplatform.controller;

import jakarta.validation.Valid;
import ma.badrchigar.ticketplatform.dto.group.GroupMessageResponse;
import ma.badrchigar.ticketplatform.dto.group.TextMessageRequest;
import ma.badrchigar.ticketplatform.security.AppUserDetails;
import ma.badrchigar.ticketplatform.service.GroupMessageService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/messages")
public class GroupMessageController {

    private final GroupMessageService groupMessageService;

    public GroupMessageController(GroupMessageService groupMessageService) {
        this.groupMessageService = groupMessageService;
    }

    @GetMapping
    public List<GroupMessageResponse> list(@PathVariable Long groupId, @AuthenticationPrincipal AppUserDetails principal) {
        return groupMessageService.list(groupId, principal.getUser()).stream()
                .map(GroupMessageResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<GroupMessageResponse> sendText(@PathVariable Long groupId,
                                                           @Valid @RequestBody TextMessageRequest request,
                                                           @AuthenticationPrincipal AppUserDetails principal) {
        var message = groupMessageService.sendText(groupId, request.content(), principal.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(GroupMessageResponse.from(message));
    }

    @PostMapping(value = "/file", consumes = "multipart/form-data")
    public ResponseEntity<GroupMessageResponse> sendFile(@PathVariable Long groupId,
                                                           @RequestParam("file") MultipartFile file,
                                                           @AuthenticationPrincipal AppUserDetails principal) {
        var message = groupMessageService.sendFile(groupId, file, principal.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(GroupMessageResponse.from(message));
    }

    @GetMapping("/{messageId}/attachment")
    public ResponseEntity<InputStreamResource> downloadAttachment(@PathVariable Long groupId,
                                                                    @PathVariable Long messageId,
                                                                    @AuthenticationPrincipal AppUserDetails principal) {
        var download = groupMessageService.downloadAttachment(groupId, messageId, principal.getUser());
        String encodedName = java.net.URLEncoder.encode(download.filename(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(encodedName, StandardCharsets.UTF_8).build().toString())
                .body(new InputStreamResource(download.stream()));
    }
}
