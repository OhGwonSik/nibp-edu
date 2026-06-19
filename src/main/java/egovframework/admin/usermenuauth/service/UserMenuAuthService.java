package egovframework.admin.usermenuauth.service;

import java.util.List;

import egovframework.admin.menu.domain.MenuDto;
import egovframework.common.auth.domain.BaseUser;

public interface UserMenuAuthService {
    List<MenuDto> selectMyMenuList(BaseUser user);
}
