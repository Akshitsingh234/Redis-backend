package virality_engine.assignment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import virality_engine.assignment.dto.CreatePostRequest;
import virality_engine.assignment.entity.Post;
import virality_engine.assignment.service.PostService;
import virality_engine.assignment.service.ViralityService;
import virality_engine.assignment.dto.CreateCommentRequest;
import virality_engine.assignment.entity.Comment;
import virality_engine.assignment.service.CommentService;

@RestController

@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final ViralityService viralityService;
    private final CommentService commentService;
    private final PostService postService;

    @PostMapping
    public Post createPost(@RequestBody CreatePostRequest request) {

        return postService.createPost(request);
    }

    @PostMapping("/{postId}/comments")
    public Comment createComment(
            @PathVariable Long postId,
            @RequestBody CreateCommentRequest request) {

        return commentService.createComment(postId, request);
    }

    @GetMapping("/{postId}/virality")
    public String getViralityScore(@PathVariable Long postId) {

        return viralityService.getScore(postId);
    }

    @PostMapping("/{postId}/like")
    public void likePost(@PathVariable Long postId) {

        viralityService.incrementScore(postId, 20);
    }

    @PostMapping("/{postId}/bot-comment")
    public Comment createBotComment(
            @PathVariable Long postId,
            @RequestBody CreateCommentRequest request) {

        return commentService.createBotComment(
                postId,
                request);
    }
}