package egovframework.admin.admin600.mapper;

import egovframework.admin.admin600.domain.*;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import java.util.List;

/**
 * @ClassName : Admin618Mapper.java
 * @Description : 비디오 관리 관련 Mapper
 *
 * @author : balee
 * @since  : 2025. 11. 27
 * @version : 1.0
 */
@Mapper
public interface Admin618Mapper {

	/**
	 * 비디오 목록 조회
	 * @param filter 검색 및 페이징 조건
	 * @return List<Admin618VO> 비디오 목록
	 */
	List<Admin618VO> selectAdmin618List(Admin618FilterDTO filter);

	/**
	 * 비디오 단건 조회
	 * @param vdoOid 검색조건(비디오번호)
	 * @return Admin618VO 비디오
	 */
	Admin618VO selectAdmin618(Long vdoOid);

	/**
	 * 비디오 등록
	 * @param admin618DTO 비디오 정보
     */
	int insertAdmin618(Admin618DTO admin618DTO);

	/**
	 * 비디오 수정
	 * @param admin618DTO 비디오 정보
     */
	int updateAdmin618(Admin618DTO admin618DTO);

	/**
	 * 비디오 삭제
	 * @param admin618DeleteDTO 비디오 정보
     */
	int deleteAdmin618(Admin618DeleteDTO admin618DeleteDTO);

	/**
	 * 비디오 엑셀 다운로드용 목록 조회
	 * @param cond 검색 조건
	 * @return List<Admin618ExcelDTO> 비디오 목록
	 */
	List<Admin618ExcelDTO> selectAdmin618ExcelList(EgovMap cond);

	/**
	 * 비디오 조회수 증가
	 * @param cnNo 비디오번호
     */
	int updateAdmin618HitCnt(Long cnNo);
}
