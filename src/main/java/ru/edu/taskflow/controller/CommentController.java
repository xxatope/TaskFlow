package ru.edu.taskflow.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.edu.taskflow.dto.request.CreateCommentRequest;
import ru.edu.taskflow.dto.response.CommentResponse;
import ru.edu.taskflow.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks/{taskId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(@PathVariable Long taskId,
                                      @Valid @RequestBody CreateCommentRequest request,
                                      @AuthenticationPrincipal UserDetails userDetails) {
        return commentService.addComment(taskId, request, userDetails.getUsername());
    }

    @GetMapping
    public List<CommentResponse> getCommentsByTaskId(@PathVariable Long taskId) {
        return commentService.getCommentsByTaskId(taskId);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long taskId,
                              @PathVariable Long commentId,
                              @AuthenticationPrincipal UserDetails userDetails) {
        commentService.deleteComment(taskId, commentId, userDetails.getUsername());
    }
}