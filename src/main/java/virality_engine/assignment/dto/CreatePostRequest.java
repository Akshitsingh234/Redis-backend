package virality_engine.assignment.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePostRequest {

    private Long authorId;

    private String content;
}