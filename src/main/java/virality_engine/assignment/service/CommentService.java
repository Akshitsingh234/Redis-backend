package virality_engine.assignment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import virality_engine.assignment.dto.CreateCommentRequest;
import virality_engine.assignment.entity.Comment;
import virality_engine.assignment.repository.CommentRepository;
import virality_engine.assignment.service.ViralityService;
import java.time.LocalDateTime;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service

@RequiredArgsConstructor
public class CommentService {

    private final NotificationService notificationService;
    private final ViralityService viralityService;
    private final CommentRepository commentRepository;

    public Comment createComment(Long postId, CreateCommentRequest request) {

        if (request.getDepthLevel() > 20) {
            throw new RuntimeException("Comment depth cannot exceed 20");
        }
        Comment comment = Comment.builder()
                .postId(postId)
                .authorId(request.getAuthorId())
                .content(request.getContent())
                .depthLevel(request.getDepthLevel())
                .createdAt(LocalDateTime.now())
                .build();

        Comment savedComment = commentRepository.save(comment);
        viralityService.incrementScore(postId, 50);
        return savedComment;
    }

    public Comment createBotComment(
            Long postId,
            CreateCommentRequest request) {

        if (request.getDepthLevel() > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Comment depth cannot exceed 20");
        }

        boolean cooldownActive = viralityService.isCooldownActive(
                request.getAuthorId(),
                request.getHumanId());

        if (cooldownActive) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Cooldown active for this bot-human interaction");
        }

        Long count = viralityService.incrementBotCount(postId);

        if (count > 100) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Bot reply limit exceeded");
        }

        Comment comment = Comment.builder()
                .postId(postId)
                .authorId(request.getAuthorId())
                .content(request.getContent())
                .depthLevel(request.getDepthLevel())
                .createdAt(LocalDateTime.now())
                .build();

        Comment savedComment = commentRepository.save(comment);

        notificationService.handleBotNotification(
                request.getHumanId(),
                "Bot " + request.getAuthorId()
                        + " replied to your post");
        viralityService.incrementScore(postId, 1);

        return savedComment;
    }
}