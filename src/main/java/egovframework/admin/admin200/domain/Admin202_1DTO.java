package egovframework.admin.admin200.domain;

import java.util.List;

import groovy.transform.ToString;
import lombok.Getter;
import lombok.Setter;

/**
 * admin202 : 수강관리
 */
@Getter
@Setter
@ToString
public class Admin202_1DTO {
	// 헤더(강의)
	private Admin202DTO courseDetail;
	
	//아이템(수강중인 유저리스트)
	private List<Admin202VO> courseApplyList;
	// 추후 유저가 올린 파일들도 담아야할수도있음.
	
}
