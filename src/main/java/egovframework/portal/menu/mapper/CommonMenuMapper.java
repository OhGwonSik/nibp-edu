package egovframework.portal.menu.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.apache.ibatis.annotations.Param;

import egovframework.common.dto.BoardRequestDto;
import egovframework.portal.menu.domain.Menu;
import egovframework.portal.menu.domain.PortalMenuDto;
import egovframework.portal.menu.domain.MenuSrchDto;

/**
 * @ClassName : CommonMenuMapper.java
 * @Description : 메뉴 관련 Mapper
 *
 * @author : balee
 * @since  : 2025. 11. 12
 * @version : 1.0
 */
@Mapper
public interface CommonMenuMapper {
    /**
     * 메뉴 목록 조회
     * @param menuSrchDto 검색조건
     * @return List<Menu> 메뉴 목록
     */
    List<Menu> selectMenuList(MenuSrchDto menuSrchDto);
    PortalMenuDto selectMenuByMenuCd(String menuCd);
    PortalMenuDto selectMenuByBoardInfo(BoardRequestDto boardRequestDto);
    List<PortalMenuDto> selectMenusByAuthLevels(@Param("authLevels") List<String> authLevels);

    PortalMenuDto selectValidBoardMenu(@Param("menuCd") String menuCd, @Param("bbsOid") Long bbsOid);
}
