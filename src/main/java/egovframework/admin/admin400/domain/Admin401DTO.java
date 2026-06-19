package egovframework.admin.admin400.domain;
import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import lombok.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin401DTO {
    private Long   userOid;  
    private String userId;
    private String userNm;
    private String instNm;
    @Encrypted
    @Masked(type = MaskingType.PHONE_MIDDLE)    
    private String mpno;        // 010-1234-5678
    @Encrypted
    @Masked(type = MaskingType.EMAIL_LOCAL)        
    private String email;       // local@domain
    private int    offlineCnt;  // 오프라인 수료 횟수
    private int    onlineCnt;   // 온라인 수료 횟수

    // 프로필 상세 영역용 추가
    private String birth;       // yyyy-MM-dd
    private String dept;        // 부서명
    private String position;    // 직위
    private String userType;    // 사용자 유형     
    private String addr;        // 주소
}
