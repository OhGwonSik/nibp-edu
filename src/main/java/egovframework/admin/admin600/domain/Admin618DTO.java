package egovframework.admin.admin600.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Admin618DTO {
    private Long vdoOid;  // 동영상 ID

    @NotBlank(message = "동영상 제목은 필수 입력값입니다.")
    @Size(min = 1, max = 100, message = "동영상 제목은 1자 이상 100자 이하로 입력해주세요.")
    private String vdoTtl; // 동영상 제목

    @NotBlank(message = "동영상 대체 텍스트(설명)는 필수 입력값입니다.")
    @Size(min = 1, max = 2000, message = "동영상 대체 텍스트는 1자 이상 2000자 이하로 입력해주세요.")
    private String vdoExpln; // 동영상 설명 (이미지 alt 속성으로 사용)

    @NotBlank(message = "동영상 링크는 필수 입력값입니다.")
    @Size(max = 255, message = "동영상 링크는 최대 255자까지 입력 가능합니다.")
    private String vdoUrl; // 동영상 링크

    @Size(max = 255, message = "썸네일 경로는 최대 255자까지 입력 가능합니다.")
    private String thmbPath; // 썸네일 이미지 경로

    private Integer inqCnt;  // 조회수

    @NotBlank(message = "공개 여부는 필수 입력값입니다.")
    @Pattern(regexp = "^[YN]$", message = "공개 여부는 Y 또는 N만 허용됩니다.")
    private String openYn;  // 공개 여부

    @Pattern(regexp = "^[YN]$", message = "사용 여부는 Y 또는 N만 허용됩니다.")
    private String useYn;  // 사용 여부

    private String regId;       // 등록자 ID
    private LocalDateTime regDt;    // 등록일시
    private String mdfcnId;       // 수정자 ID
    private LocalDateTime mdfcnDt;    // 수정일시
}
