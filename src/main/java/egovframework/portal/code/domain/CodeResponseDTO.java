package egovframework.portal.code.domain;

import lombok.*;

/**
 * @ClassName : CodeResponseDTO.java
 * @Description : 공통 코드 응답 정보
 *
 * @author : jhkim
 * @since  : 2025. 12. 04
 * @version : 1.0
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeResponseDTO {
    private Integer cdOid;
    private Integer grpCdOid;
    private String cdVal; // 코드값
    private String cdNm; // 코드명
    private String upCdVal; // 상위코드
    private String cdExpln; // 코드설명
    private Integer cdSeq; // 정렬순서
    private String useYn; // 사용여부
    private String atrb1; // 속성1
    private String atrb2; // 속성2
    private String atrb3; // 속성3
    private String atrb4; // 속성4
    private String atrb5; // 속성5
}
