package egovframework.admin.usermenuauth.mapper;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.admin.menu.domain.MenuDto;
import egovframework.admin.usermenuauth.domain.UserMenuAuth;
import egovframework.common.auth.domain.BaseUser;

@Mapper
public interface UserMenuAuthMapper {
    List<MenuDto> selectMyMenuList(BaseUser user);
    UserMenuAuth selectValidAuth(@Param("userOid") Long userOid, @Param("menuOid") Long menuOid, @Param("now") LocalDate now);
}
