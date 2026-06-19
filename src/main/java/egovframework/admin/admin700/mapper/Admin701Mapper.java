package egovframework.admin.admin700.mapper;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin700.domain.Admin701VO;

import java.util.List;

@Mapper
public interface Admin701Mapper {
	/**
	 * 교육생 유형별 통계 조회
	 * @param egovMap 검색 조건 (start_date, end_date)
	 * @return 교육 과정별 교육생 유형별 수료/미수료 통계 목록
	 */
	List<Admin701VO> selectAdmin701List(EgovMap egovMap);
}
