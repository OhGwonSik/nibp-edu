package egovframework.admin.admin100.domain;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

/**
 * admin102 : 휴면계정
 */
@Getter
@Setter
@ToString
public class Admin102VO {
	private Integer userId;
	private String userNm;
	private String inactiveYn;
}
