package egovframework.admin.admin600.service;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin600.domain.Admin613VO;

public interface Admin613Service {
	List<Admin613VO> selectPopupNoticeList(EgovMap egovMap);
	
	void upsertPopupNotice(EgovMap egovMap);
}
