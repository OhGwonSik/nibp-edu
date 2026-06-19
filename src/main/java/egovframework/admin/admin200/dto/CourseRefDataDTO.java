package egovframework.admin.admin200.dto;

import lombok.*;
import javax.validation.constraints.*;

/**
 * @ClassName : CourseRefDataDTO
 * @Description : 교육과정 참고자료 DTO
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRefDataDTO {

    private Long refDataNo;

    private Long courseNo;

    @NotBlank(message = "참고자료명은 필수 입력값입니다.")
    @Size(max = 200, message = "참고자료명은 200자 이내로 입력해주세요.")
    private String refDataNm;

    @Size(max = 500, message = "참고자료 설명은 500자 이내로 입력해주세요.")
    private String refDataDesc;

    private String refDataUrl;

    private Long fileOid;

    @PositiveOrZero
    private Integer refDataOrder;

    private String regId;
    private String mdfcnId;
}