package egovframework.portal.menu.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
public class MenuSrchDto {
    private String menuOid;       //메뉴번호
    private String menuCd;       //메뉴코드
    // 추후 메뉴 접근 권한 등 적용 고려
    // private String userId;
}
