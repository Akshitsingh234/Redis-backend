package virality_engine.assignment.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCommentRequest {

    private Long authorId;
    private Long humanId;
    private String content;

    private Integer depthLevel;
}