package ru.edu.taskflow.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.edu.taskflow.dto.request.CreateCommentRequest;
import ru.edu.taskflow.dto.response.CommentResponse;
import ru.edu.taskflow.dto.response.TaskResponse;
import ru.edu.taskflow.entity.Task;
import ru.edu.taskflow.entity.TaskComment;

@Mapper(componentModel = "spring")
public interface CommentMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "task", ignore = true)
    @Mapping(target = "author", ignore = true)
    TaskComment toTaskComment(CreateCommentRequest comment);

    @Mapping(source = "author.id", target = "authorId")
    @Mapping(source = "author.fullName", target = "authorName")
    CommentResponse toCommentResponse(TaskComment comment);
}
