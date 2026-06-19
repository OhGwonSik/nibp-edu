package egovframework.portal.board.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class BoardPostDetailDTO extends BoardPostDTO {

    private List<BoardAttachDTO> attachList;
    private List<BoardCommentDTO> commentList;

}
