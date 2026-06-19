package egovframework.admin.admin200.dto;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.*;
import java.time.LocalDate;

/**
 * @ClassName : CourseProgramDTO
 * @Description : 교육과정 프로그램 DTO
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseProgramDTO {

    private Long crclmPrgrmOid;

    private Long crclmOid;

    @NotBlank(message = "프로그램명은 필수 입력값입니다.")
    @Size(max = 100, message = "프로그램명은 100자 이내로 입력해주세요.")
    private String crclmPrgrmNm;

    @Size(max = 2000, message = "프로그램 내용은 2000자 이내로 입력해주세요.")
    private String programContent;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate programDt;

    @Size(max = 100)
    private String instructorNm;

    @PositiveOrZero
    private Integer programOrder;

    private String regId;
    private String mdfcnId;
}