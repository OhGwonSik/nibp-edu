package egovframework.portal.menu.service;

import java.util.List;

import egovframework.common.dto.BoardRequestDto;
import egovframework.portal.menu.domain.PortalMenuDto;

public interface MenuService {
    /**
     * 게시판 메뉴 상세 조회
     * @param boardRequestDto 게시판 요청 DTO
     * @return 메뉴 DTO
     */
    PortalMenuDto selectBoardMenuDetail(BoardRequestDto boardRequestDto);
    PortalMenuDto selectMenuByMenuCd(String menuCd);

    /**
     * 현재 사용자 권한 기준 메뉴 목록 조회
     * - 익명(비로그인): menuAuthLv = common
     * - 로그인: menuAuthLv = common, user
     */
    List<PortalMenuDto> selectMenusForCurrentUser();

    /**
     * 동적 게시판 메뉴-게시판 연결 검증
     * @param menuCd 메뉴 코드
     * @param bbsOid 게시판 OID
     * @return 유효한 경우 메뉴 DTO, 아닌 경우 null
     */
    PortalMenuDto selectValidBoardMenu(String menuCd, Long bbsOid);
}