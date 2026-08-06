package ma.badrchigar.ticketplatform.controller;

import jakarta.validation.Valid;
import ma.badrchigar.ticketplatform.dto.group.GroupCreateRequest;
import ma.badrchigar.ticketplatform.dto.group.GroupResponse;
import ma.badrchigar.ticketplatform.dto.group.JoinGroupRequest;
import ma.badrchigar.ticketplatform.model.ChatGroup;
import ma.badrchigar.ticketplatform.security.AppUserDetails;
import ma.badrchigar.ticketplatform.service.GroupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public List<GroupResponse> list(@AuthenticationPrincipal AppUserDetails principal) {
        var user = principal.getUser();
        return groupService.listForUser(user).stream()
                .map(g -> GroupResponse.from(g, g.getCreatedBy().getId().equals(user.getId())))
                .toList();
    }

    @GetMapping("/{id}")
    public GroupResponse get(@PathVariable Long id, @AuthenticationPrincipal AppUserDetails principal) {
        var user = principal.getUser();
        ChatGroup group = groupService.get(id, user);
        return GroupResponse.from(group, group.getCreatedBy().getId().equals(user.getId()));
    }

    @PostMapping
    public ResponseEntity<GroupResponse> create(@Valid @RequestBody GroupCreateRequest request,
                                                 @AuthenticationPrincipal AppUserDetails principal) {
        ChatGroup group = groupService.create(request.name(), principal.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(GroupResponse.from(group, true));
    }

    @PostMapping("/join")
    public GroupResponse join(@Valid @RequestBody JoinGroupRequest request,
                               @AuthenticationPrincipal AppUserDetails principal) {
        var user = principal.getUser();
        ChatGroup group = groupService.joinByCode(request.code(), user);
        return GroupResponse.from(group, group.getCreatedBy().getId().equals(user.getId()));
    }
}
