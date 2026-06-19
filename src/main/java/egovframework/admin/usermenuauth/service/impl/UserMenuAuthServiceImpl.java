package egovframework.admin.usermenuauth.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import egovframework.admin.menu.domain.MenuDto;
import egovframework.admin.usermenuauth.mapper.UserMenuAuthMapper;
import egovframework.admin.usermenuauth.service.UserMenuAuthService;
import egovframework.common.auth.domain.BaseUser;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserMenuAuthServiceImpl extends EgovAbstractServiceImpl implements UserMenuAuthService {
    private final UserMenuAuthMapper userMenuAuthMapper;

    @Override
    public List<MenuDto> selectMyMenuList(BaseUser user) {
        return userMenuAuthMapper.selectMyMenuList(user);
    }
}
