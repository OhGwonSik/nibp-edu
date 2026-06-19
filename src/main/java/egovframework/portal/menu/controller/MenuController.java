package egovframework.portal.menu.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import egovframework.common.dto.ApiResponse;
import egovframework.portal.menu.domain.PortalMenuDto;
import egovframework.portal.menu.service.MenuService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/common/menu")
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PortalMenuDto>>> getMenus() {
        List<PortalMenuDto> menus = menuService.selectMenusForCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(menus));
    }
}
