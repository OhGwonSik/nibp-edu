package egovframework.admin.admin100.domain;

import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import egovframework.common.file.domain.FileDTO;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin101_1ResponseUserDetailDto {
    private String userOid;
    private String userId;
    private String userNmKorn;
    private String userNmEng;
    private String brdt;
    private String mpnoPfx;
    @Encrypted
    @Masked(type = MaskingType.PHONE_MIDDLE_ONLY)
    private String mpnoMid;
    private String mpnoSfx;
    @Encrypted
    @Masked(type = MaskingType.EMAIL_LOCAL_ONLY)
    private String emlLcal;
    private String emlDmn;
    private String emlInpTyp;
    private Long instOid;
    private String instNm;
    private String deptNm;
    private String jbpsNm;
    private String useYn;
    private String emlRcptnAgreYn;
    private List<FileDTO> certificateFileList;
}
