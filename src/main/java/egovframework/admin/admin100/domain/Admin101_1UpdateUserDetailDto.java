package egovframework.admin.admin100.domain;

import egovframework.common.annotation.Encrypted;
import egovframework.common.annotation.Masked;
import egovframework.common.enums.MaskingType;
import egovframework.common.file.domain.AttachedFileDTO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

@Getter
@Setter
@ToString
public class Admin101_1UpdateUserDetailDto {
    @NotBlank
    private String userOid;
    @NotBlank
    private String userId;
    @NotBlank
    @Size(min = 1, max = 50, message = "성명(한글)은 1자 이상 50자 이하로 입력해주세요.")
    private String userNmKorn;
    @NotBlank
    @Size(min = 1, max = 50, message = "성명(영문)은 1자 이상 50자 이하로 입력해주세요.")
    private String userNmEng;
    @NotBlank
    @Size(min = 8, max = 8, message = "생년월일은 8자로 입력해주세요.")
    @Pattern(regexp = "^[0-9]{8}$", message = "생년월일은 8자로 입력해주세요.")
    private String brdt;
    @Size(min = 3, max = 3, message = "휴대폰 번호는 3자로 입력해주세요.")
    @Pattern(regexp = "^(010|011|016|017|018|019)$", message = "휴대폰 번호 형식에 맞지 않습니다.")
    private String mpnoPfx;
    @Size(min = 4, max = 4, message = "휴대폰 번호는 4자로 입력해주세요.")
    @Pattern(regexp = "^\\d{4}$", message = "휴대폰 번호 형식에 맞지 않습니다.")
    @Encrypted
    @Masked(type = MaskingType.PHONE_MIDDLE_ONLY)
    private String mpnoMid;
    @Size(min = 4, max = 4, message = "휴대폰 번호는 4자로 입력해주세요.")
    @Pattern(regexp = "^\\d{4}$", message = "휴대폰 번호 형식에 맞지 않습니다.")
    private String mpnoSfx;
    @Encrypted
    @Masked(type = MaskingType.EMAIL_LOCAL_ONLY)
    @Size(min = 1, max = 64, message = "이메일 주소는 1자 이상 64자 이하로 입력해주세요.")
    @Pattern(regexp = "^[a-zA-Z0-9]([._-]?[a-zA-Z0-9]+)*$", message = "올바른 이메일 형식이 아닙니다.")
    private String emlLcal;
    @Size(min = 1, max = 255, message = "이메일 도메인은 1자 이상 255자 이하로 입력해주세요.")
    @Pattern(regexp = "^([a-zA-Z0-9]([a-zA-Z0-9\\-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}$", message = "맞지 않는 이메일 형식입니다.") // 도메인 정규식
    private String emlDmn;
    private String emlInpTyp;
    @Min(value = 1, message = "소속기관코드는 1 이상이어야 합니다.")
    private Long instOid;
    @Size(min = 1, max = 100, message = "기관명은 1자 이상 100자 이하로 입력해주세요.")
    private String instNm;    
    @Size(min = 1, max = 100, message = "부서명은 1자 이상 100자 이하로 입력해주세요.")
    private String deptNm;
    @Size(min = 1, max = 50, message = "직급명은 1자 이상 50자 이하로 입력해주세요.")
    private String jbpsNm;
    @NotBlank
    @Pattern(regexp = "^[YN]$", message = "Y 또는 N 값만 허용됩니다.")
    private String useYn;
    @Pattern(regexp = "^[YN]$", message = "Y 또는 N 값만 허용됩니다.")
    private String emlRcptnAgreYn;

    /**
     * 프런트에서 청크 업로드 후 전달하는 임시 파일 메타 정보 목록
     * - originalFileName: 사용자가 올린 원본 파일명
     * - storedFileName:   서버에 임시 저장된 랜덤 파일명
     * - filePath:         임시 저장 경로(temp-chunks/...)
     * - fileSize/fileExt: 용량/확장자
     */
    private List<AttachedFileDTO> attachedFiles;

    /**
     * 기존 첨부 중 사용자가 삭제한 파일의 file_oid 목록 (file.file_oid)
     */
    private List<Long> deleteAttachNos;
}
