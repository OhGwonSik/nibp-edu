package egovframework.admin.admin600.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin600.domain.Admin613VO;

@Mapper
public interface Admin613Mapper {
	List<Admin613VO> selectPopupNoticeList(EgovMap egovMap);
	
	int insertPopupNotice(EgovMap egovMap);
	
	int updatePopupNotice(EgovMap egovMap);
	
	int deletePopupNotice(EgovMap egovMap);
}
