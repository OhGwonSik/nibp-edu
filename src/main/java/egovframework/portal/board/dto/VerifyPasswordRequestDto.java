package egovframework.portal.board.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class VerifyPasswordRequestDto {
    private Long postId;
    @ToString.Exclude
    private String password;
}
