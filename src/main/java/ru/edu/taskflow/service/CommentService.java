package ru.edu.taskflow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.taskflow.dto.request.CreateCommentRequest;
import ru.edu.taskflow.dto.response.CommentResponse;
import ru.edu.taskflow.entity.Task;
import ru.edu.taskflow.entity.TaskComment;
import ru.edu.taskflow.entity.User;
import ru.edu.taskflow.exception.ResourceNotFoundException;
import ru.edu.taskflow.mapper.CommentMapper;
import ru.edu.taskflow.repository.TaskCommentRepository;
import ru.edu.taskflow.repository.TaskRepository;
import ru.edu.taskflow.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import java.util.List;

@Service
public class CommentService {
    private final TaskCommentRepository taskCommentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    public CommentService(TaskCommentRepository taskCommentRepository, TaskRepository taskRepository, UserRepository userRepository, CommentMapper commentMapper) {
        this.taskCommentRepository = taskCommentRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.commentMapper = commentMapper;
    }
    @Transactional
    public CommentResponse addComment(Long taskId, CreateCommentRequest request, String userEmail){
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new ResourceNotFoundException("user not found"));
        TaskComment comment = commentMapper.toTaskComment(request);
            comment.setAuthor(user);
            comment.setTask(task);
        TaskComment savedComment = taskCommentRepository.save(comment);
        return commentMapper.toCommentResponse(savedComment);
    }
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByTaskId(Long taskId){
    if(!taskRepository.existsById(taskId)){
        throw new ResourceNotFoundException("task not found");
    }
    return taskCommentRepository.findAllByTaskIdOrderByCreatedAtAsc(taskId).stream()
            .map(commentMapper :: toCommentResponse)
            .toList();
    }
    @Transactional
    public void deleteComment(Long taskId, Long commentId, String userEmail) {
        TaskComment comment = taskCommentRepository.findById(commentId).orElseThrow(() -> new ResourceNotFoundException("comment not found"));
        if (!comment.getTask().getId().equals(taskId)) throw new ResourceNotFoundException("not found comment");
        if (!comment.getAuthor().getEmail().equals(userEmail)) throw new AccessDeniedException("u can delete only your own comments");
        taskCommentRepository.delete(comment);
    }
}

