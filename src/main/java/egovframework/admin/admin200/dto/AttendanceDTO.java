package egovframework.admin.admin200.dto;

import lombok.Data;

@Data
public class AttendanceDTO {
    private Integer crclmOid;

    private Long userOid;
    private String userId;
    private Long crclmPrgrmOid;

    // "YYYY-MM-DD" 형태로 내려주기(프론트에서 바로 씀)
    private String crclmPrgrmDt;

    // "출석"/"결석"
    private String atndcStts;
}
