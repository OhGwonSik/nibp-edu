package egovframework.admin.admin200.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * admin202 : 수료관리 레코드 조회용 DTO
 */
@Getter
@Setter
@ToString
public class Admin202CompletionMngDTO {
	private Long crclmOid;
	private Long crclmAplyOid;
	private String cmcrsYn;
}
