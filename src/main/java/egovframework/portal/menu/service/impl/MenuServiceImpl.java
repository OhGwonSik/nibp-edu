package egovframework.portal.menu.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import egovframework.common.dto.BoardRequestDto;
import egovframework.portal.menu.domain.PortalMenuDto;
import egovframework.portal.menu.mapper.CommonMenuMapper;
import egovframework.portal.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @ClassName : MenuServiceImpl.java
 * @Description : 메뉴 관리 서비스 구현체
 *
 * @author : balee
 * @since  : 2025. 11. 12
 * @version : 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends EgovAbstractServiceImpl implements MenuService {
    private final CommonMenuMapper commonMenuMapper;

    @Override
    public PortalMenuDto selectBoardMenuDetail(BoardRequestDto boardRequestDto) {
        return commonMenuMapper.selectMenuByBoardInfo(boardRequestDto);
    }

    @Override
    public PortalMenuDto selectMenuByMenuCd(String menuCd) {
        return commonMenuMapper.selectMenuByMenuCd(menuCd);
    }

    @Override
    public List<PortalMenuDto> selectMenusForCurrentUser() {
        // 로그인 여부에 따라 menuAuthLv 리스트 결정
//        Object user = SecurityUtil.getUser();
//        boolean isAnonymous = (user == null);
//
//        log.info("selectMenusForCurrentUser / user={}, isAnonymous={}", user, isAnonymous);
//
//        if (isAnonymous) {
//            return commonMenuMapper.selectMenusByAuthLevels(List.of("COMMON"));
//        } else {
            return commonMenuMapper.selectMenusByAuthLevels(List.of("COMMON", "USER"));
//        }
    }

    @Override
    public PortalMenuDto selectValidBoardMenu(String menuCd, Long bbsOid) {
        return commonMenuMapper.selectValidBoardMenu(menuCd, bbsOid);
    }
}
