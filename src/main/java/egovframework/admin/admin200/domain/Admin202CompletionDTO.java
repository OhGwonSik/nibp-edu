package egovframework.admin.admin200.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 수료 시간 확인 전용 DTO
 */
@Getter
@Setter
@ToString
public class Admin202CompletionDTO {
	private Integer crclmOid;
	private Integer crclmAplyOid;
	private String userId;
	private Integer lrnHrVl;
	private String lrnHrUnit;

	// data field
	private Long totalAttendMinutes;  // 총 출석 시간 (분)
	private Long requiredMinutes;     // 필수 학습 시간 (분)
	private String canComplete;       // 수료 가능 여부 (Y/N)
}

