package virality_engine.assignment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import virality_engine.assignment.dto.CreatePostRequest;
import virality_engine.assignment.entity.Post;
import virality_engine.assignment.repository.PostRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    public Post createPost(CreatePostRequest request) {

        Post post = Post.builder()
                .authorId(request.getAuthorId())
                .content(request.getContent())
                .createdAt(LocalDateTime.now())
                .build();

        return postRepository.save(post);
    }
}