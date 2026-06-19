package egovframework.admin.admin200.dto;

import lombok.*;
import javax.validation.constraints.*;

/**
 * @ClassName : CourseMaterialDTO
 * @Description : 교육과정 교육자료 DTO
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseMaterialDTO {

    private Long materialNo;

    private Long courseNo;

    @NotBlank(message = "교육자료명은 필수 입력값입니다.")
    @Size(max = 200, message = "교육자료명은 200자 이내로 입력해주세요.")
    private String materialNm;

    @Size(max = 500, message = "교육자료 설명은 500자 이내로 입력해주세요.")
    private String materialDesc;

    private String materialType;

    private Long fileOid;

    @PositiveOrZero
    private Integer materialOrder;

    private String regId;
    private String mdfcnId;
}