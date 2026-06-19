package egovframework.portal.menu.domain;

import lombok.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * @ClassName : Menu.java
 * @Description : 메뉴 정보 / target inst
 *
 * @author : balee
 * @since  : 2025. 11. 12
 * @version : 1.0
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Menu {
    private static final long serialVersionUID = 1L;

    private Long menuOid;          // bigint(20) 메뉴번호
    @NotBlank(message = "메뉴명은 필수 입력값입니다.")
    @Size(max = 100, message = "메뉴명은 100자 이하로 입력해주세요.")
    private String menuNm;        // varchar(100) 메뉴명
    private String menuPage;  // varchar(50) 메뉴페이지
    @NotBlank(message = "메뉴코드는 필수 입력값입니다.")
    @Size(max = 50, message = "메뉴코드는 50자 이하로 입력해주세요.")
    private String menuCd;        // varchar(50) 메뉴코드
    @Size(max = 500, message = "메뉴URL은 500자 이하로 입력해주세요.")
    private String menuUrl;       // varchar(500) 메뉴URL
    private Long upMenuOid;    // bigint(20) 상위메뉴번호
    @NotNull(message = "메뉴레벨은 필수 입력값입니다.")
    private Integer menuLv;    // int(11) 메뉴레벨
    @NotNull(message = "메뉴순서는 필수 입력값입니다.")
    private Integer menuSeq;    // int(11) 메뉴순서
    @Size(max = 10, message = "메뉴타입은 10자 이하로 입력해주세요.")
    private String menuType;      // enum('LARGE','MIDDLE','SMALL','PAGE','TAB','BOARD','HIDDEN') 메뉴타입
    @Pattern(regexp = "^[YN]$", message = "Y 또는 N만 입력 가능합니다.")
    @Size(max = 1, message = "사용여부는 1자 이하로 입력해주세요.")
    private String bbsUseYn;         // char(1) 사용여부
    @Pattern(regexp = "^[YN]$", message = "Y 또는 N만 입력 가능합니다.")
    @Size(max = 1, message = "사용여부는 1자 이하로 입력해주세요.")
    private String useYn;         // char(1) 사용여부
    @Pattern(regexp = "^[YN]$", message = "Y 또는 N만 입력 가능합니다.")
    @Size(max = 1, message = "새창열기여부는 1자 이하로 입력해주세요.")
    private String npagYn;   // char(1) 새창열기여부
    @Size(max = 100, message = "아이콘클래스는 100자 이하로 입력해주세요.")
    private String iconNm;     // varchar(100) 아이콘클래스
    @Pattern(regexp = "^[YN]$", message = "Y 또는 N만 입력 가능합니다.")
    @Size(max = 1, message = "표시여부는 1자 이하로 입력해주세요.")
    private String expsrYn;         // char(1) 표시여부
    @Size(max = 500, message = "메뉴설명은 500자 이하로 입력해주세요.")
    private String menuExpln;      // varchar(500) 메뉴설명
    private String menuAuthLv;
    @Size(max = 10, message = "등록자ID는 10자 이하로 입력해주세요.")
    private String regId;     // varchar(10) 등록자ID (서버에서 자동 설정)
    private LocalDateTime regDt;  // timestamp 등록일시
    @Size(max = 10, message = "수정자ID는 10자 이하로 입력해주세요.")
    private String mdfcnId;     // varchar(10) 수정자ID
    private LocalDateTime mdfcnDt;  // timestamp 수정일시
}
