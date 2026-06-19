package egovframework.admin.menu.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.admin.menu.domain.MenuDto;

@Mapper
public interface MenuMapper {
//    Long selectMenuNoByMenuCd(String menuCd);
    List<MenuDto> selectMenusByMenuPage(String menuPage);
}

