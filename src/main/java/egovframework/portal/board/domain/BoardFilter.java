package egovframework.portal.board.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
public class BoardFilter {
	
	private String isAdmin;
	private String delYn;
    private Integer page;
    private Integer size;
    @Builder.Default
    private String sortBy = "post_oid DESC";
}
