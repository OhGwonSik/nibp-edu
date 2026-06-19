package egovframework.common.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BoardRequestDto {
    private Long bbsOid;
    private Long bbsPstOid;
    private String menuPage;
    private String menuCd;
    private String openYn;
    
    private String keyword;
    private String searchType;
    private String ctgry;
    private String isAdmin;
    private String delYn;
}
