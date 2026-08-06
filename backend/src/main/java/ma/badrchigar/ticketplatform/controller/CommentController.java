package ma.badrchigar.ticketplatform.controller;

import jakarta.validation.Valid;
import ma.badrchigar.ticketplatform.dto.comment.CommentRequest;
import ma.badrchigar.ticketplatform.dto.comment.CommentResponse;
import ma.badrchigar.ticketplatform.security.AppUserDetails;
import ma.badrchigar.ticketplatform.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<CommentResponse> list(@PathVariable Long ticketId, @AuthenticationPrincipal AppUserDetails principal) {
        return commentService.list(ticketId, principal.getUser()).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<CommentResponse> add(@PathVariable Long ticketId,
                                                @Valid @RequestBody CommentRequest request,
                                                @AuthenticationPrincipal AppUserDetails principal) {
        var comment = commentService.add(ticketId, request.content(), principal.getUser());
        return ResponseEntity.status(HttpStatus.CREATED).body(CommentResponse.from(comment));
    }
}
