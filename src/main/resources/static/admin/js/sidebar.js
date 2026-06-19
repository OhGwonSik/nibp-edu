const menu = {
    menuData: [],

    baseMenu: ['/admin/main', '/admin/login'],

    async loadMenuData() {
        if (this.menuData.length > 0) {
            return this.menuData;
        }

        try {
            this.menuData = await API.get('/api/admin/menu/my_menu', {}, {showLoading: false});
            return this.menuData;
        } catch (error) {
            console.error('메뉴 로드 실패:', error);
            return [];
        }
    }
};

const sidebar = {

    /**
     * 초기 로드
     */
    async init() {
        await this.fnLoadMenu();
        this.initEvent();
    },

    /**
     * 메뉴 데이터 조회
     */
    async fnLoadMenu() {
        const data = await menu.loadMenuData();
        this.renderSideBar(data);
    },

    /**
     * 현재 URL과 일치하는 메뉴 활성화
     */
    fnSetActiveMenu() {
        const currentPath = window.location.pathname;
        let foundMatch = false;

        // 모든 링크 검색
        $('#admin_sidebar a').each((index, element) => {
            const $a = $(element);
            const href = $a.attr('href');

            if (href && href !== 'javascript:;' && href !== '#none' && href === currentPath) {
                foundMatch = true;
                $a.addClass('on');

                // 현재 링크의 가장 가까운 li 찾기
                const $currentLi = $a.closest('li');

                // 1레벨 메뉴 찾기
                const $level1Li = $a.closest('#admin_sidebar > ul > li');
                $level1Li.addClass('on').find('> ul').show();

                // 부모 체인을 따라가며 모든 부모 ul 열기
                let $tempLi = $currentLi;
                while ($tempLi.length > 0 && $tempLi[0] !== $level1Li[0]) {
                    const $parentUl = $tempLi.parent();
                    if ($parentUl.prop('tagName') === 'UL') {
                        $parentUl.show();
                    }
                    $tempLi = $parentUl.closest('li');
                }

                // 2레벨 메뉴인 경우 같은 1레벨의 모든 2레벨과 3레벨 메뉴 열기
                const $level2Ul = $currentLi.find('> ul');
                if ($level2Ul.length > 0) {
                    // 같은 1레벨 아래의 모든 2레벨 메뉴 열기
                    $level1Li.find('> ul > li > a').each(function() {
                        $(this).closest('li').find('> ul').show();
                    });
                }

                const menuClass = $level1Li.attr('class')?.split(' ').find(cls => cls.startsWith('menu'));
                if (menuClass) {
                    localStorage.setItem('activeLnbMenu', menuClass);
                    localStorage.setItem('activeLnbUrl', href);
                }
            }
        });

        // 정확한 경로 매칭이 없으면 저장된 정보로 메뉴 열기
        if (!foundMatch) {
            const savedMenuClass = localStorage.getItem('activeLnbMenu');
            const savedUrl = localStorage.getItem('activeLnbUrl');

            if (savedMenuClass && savedUrl) {
                const $activeLi = $(`#admin_sidebar .${savedMenuClass}`);
                if ($activeLi.length > 0) {
                    $activeLi.addClass('on').find('> ul').show();

                    // 저장된 URL과 일치하는 2레벨 메뉴 찾아서 그것의 3레벨만 열기
                    $activeLi.find('> ul > li > a').each(function() {
                        const $link = $(this);
                        if ($link.attr('href') === savedUrl) {
                            // 이 2레벨의 3레벨 메뉴 열기
                            const $level2Li = $link.closest('li');
                            const $level3Ul = $level2Li.find('> ul');
                            if ($level3Ul.length > 0) {
                                $level3Ul.show();
                            }
                        }
                    });
                }
            }
        }
    },

    /**
     * 메뉴 데이터 맵 생성 (동적 depth 버전)
     */
    fnBuildMenuMap(menuData) {
        // 사용 가능한 메뉴만 필터링
        const activeMenus = menuData.filter(m => m.useYn === 'Y');

        // upMenuOid 기준 children 맵 생성
        const childrenMap = {};
        activeMenus.forEach(menu => {
            if (menu.upMenuOid) {
                if (!childrenMap[menu.upMenuOid]) {
                    childrenMap[menu.upMenuOid] = [];
                }
                childrenMap[menu.upMenuOid].push(menu);
            }
        });

        // 각 메뉴에 subMenus 추가 (재귀적으로)
        const addSubMenus = (menu) => {
            const children = childrenMap[menu.menuOid] || [];
            menu.subMenus = children
                .sort((a, b) => a.menuSeq - b.menuSeq)
                .map(child => {
                    const childWithSubs = { ...child };
                    addSubMenus(childWithSubs);
                    return childWithSubs;
                });
        };

        // 1레벨 메뉴만 필터링하고 subMenus 추가
        const level1Menus = activeMenus
            .filter(m => m.menuLv === 1)
            .map(menu => {
                const menuWithSubs = { ...menu };
                addSubMenus(menuWithSubs);
                return menuWithSubs;
            })
            .sort((a, b) => a.menuSeq - b.menuSeq);

        return level1Menus;
    },

    /**
     * 1레벨 메뉴 요소 생성
     */
    fnCreateMenuItem(menu, index) {
        const menuClass = `menu${String(index + 1).padStart(2, '0')}`;
        const $li = $(`<li class="${menuClass}"></li>`);

        const menuLink = menu.menuUrl && menu.subMenus.length === 0 ? menu.menuUrl : 'javascript:;';
        const targetAttr = menu.newWindowYn === 'Y' ? ' target="_blank"' : '';
        const $a = $(`<a href="${menuLink}"${targetAttr}><span>${menu.menuNm}</span></a>`);
        $li.append($a);

        if (menu.subMenus.length > 0) {
            const $subUl = this.fnCreateSubMenu(menu.subMenus);
            $li.append($subUl);
        }

        return $li;
    },

    /**
     * 서브 메뉴 요소 생성 (재귀 버전 - 모든 depth 처리)
     */
    fnCreateSubMenu(subMenus) {
        const $subUl = $('<ul style="display:none;"></ul>');

        subMenus.forEach(subMenu => {
            const menuLink = subMenu.menuUrl || '#none';
            const targetAttr = subMenu.newWindowYn === 'Y' ? ' target="_blank"' : '';
            const $subLi = $(`<li><a href="${menuLink}"${targetAttr}><span>${subMenu.menuNm}</span></a></li>`);

            // 하위 메뉴가 있으면 재귀적으로 추가
            if (subMenu.subMenus && subMenu.subMenus.length > 0) {
                const $childUl = this.fnCreateSubMenu(subMenu.subMenus);
                $subLi.append($childUl);
            }

            $subUl.append($subLi);
        });

        return $subUl;
    },

    /**
     * 메뉴 생성
     */
    renderSideBar(menuData) {
        const $sidebar = $('#admin_sidebar > ul');

        if ($sidebar.length === 0) {
            console.error('사이드바 요소를 찾을 수 없습니다.');
            return;
        }

        $sidebar.empty();

        const menuMap = this.fnBuildMenuMap(menuData);

        menuMap.forEach((menu, index) => {
            const $menuItem = this.fnCreateMenuItem(menu, index);
            $sidebar.append($menuItem);
        });

        this.fnSetActiveMenu();
        this.initMenuToggle();
    },

    /**
     * 메뉴 클릭 토글 이벤트 초기화
     */
    initMenuToggle() {
        $('#admin_sidebar').on('click', 'a', function(e) {
            const $a = $(this);
            const $li = $a.closest('li');
            const $subUl = $li.find('> ul');

            // 하위 메뉴가 있는 경우
            if ($subUl.length > 0) {
                // 링크가 'javascript:;' 또는 '#none'인 경우만 토글
                const href = $a.attr('href');
                if (href === 'javascript:;' || href === '#none') {
                    e.preventDefault();
                    $subUl.slideToggle(100);
                } else {
                    // 실제 URL이 있는 경우 서브메뉴 열기만 함
                    $subUl.slideDown(100);
                }
            }
        });
    },

    initEvent() {
        document.getElementById("admin_sidebar_search").addEventListener("keyup", function (e) {
            sidebar.search();
        });

        document.getElementById("admin_sidebar_search_icon").addEventListener("click", function (e) {
            sidebar.search();
        });
    },

    search() {
        const menuDom = document.getElementById("admin_sidebar");
        const menuList = menuDom.querySelectorAll("nav#admin_sidebar ul > li");
        const searchValue = document.getElementById("admin_sidebar_search").value;
        
        menuList.forEach(menu => {
            const menuText = menu.textContent.toLowerCase();
            if (menuText.includes(searchValue.toLowerCase())) {
                menu.style.display = "block";
            } else {
                menu.style.display = "none";
            }
        });
    }
};

const location_menu = {

    /**
     * 초기 로드
     */
    async init() {
        await this.fnLoadMenu();
    },

    /**
     * 메뉴 데이터 조회
     */
    async fnLoadMenu() {
        const data = await menu.loadMenuData();
        // this.fnSetLocation(data);
    },

    /**
     * 경로 생성
     */
    fnSetLocation(menuData) {
        const currentPath = window.location.pathname;
        const $locationUl = $('#admin_location');

        if ($locationUl.length === 0) {
            console.error('location 요소를 찾을 수 없습니다.');
            return;
        }

        // 홈 제외하고 초기화
        $locationUl.find('li:not(.home)').remove();

        // 현재 경로와 일치하는 메뉴 찾기
        let currentMenu = menuData.find(menu => menu.menuUrl === currentPath);

        // 메뉴 조회 결과가 없거나 기본 메뉴가 아닌 경우 3레벨 메뉴로 간주
        if (!currentMenu && !menu.baseMenu.includes(currentPath)) {
            // URL에서 페이지 ID 추출 (예: /admin/page/admin502-1 → admin502-1)
            const pageId = currentPath.split('/').pop();

            // - 기준으로 부모 페이지 ID 추출 (예: admin502-1 → admin502)
            if (pageId.includes('-')) {
                const parentPageId = pageId.split('-')[0];

                // 부모 메뉴 URL 구성
                const parentPath = currentPath.substring(0, currentPath.lastIndexOf('/') + 1) + parentPageId;

                // 부모 메뉴 찾기
                const parentMenu = menuData.find(menu => menu.menuUrl === parentPath);

                if (parentMenu) {
                    // 부모 메뉴 breadcrumb 생성
                    const locations = this.fnBuildLocations(parentMenu, menuData);

                    // 현재 페이지 정보 추가
                    const currentPageTitle = this.fnGetCurrentPageTitle();
                    locations.push({
                        name: currentPageTitle,
                        url: currentPath,
                        level: 3
                    });

                    this.renderLocation(locations);
                    return;
                }
            }

            return;
        }

        // 부모 메뉴들을 찾아서 breadcrumb 생성
        const locations = this.fnBuildLocations(currentMenu, menuData);
        this.renderLocation(locations);
    },

    /**
     * 현재 페이지 제목 가져오기 (title 태그에서 추출)
     */
    fnGetCurrentPageTitle() {
        const titleTag = document.title;
        if (titleTag && titleTag.includes('>')) {
            const titleParts = titleTag.split('>');
            return titleParts.pop().trim();
        }
        return '상세정보';
    },

    /**
     * location 요소 만들기
     */
    fnBuildLocations(currentMenu, menuData) {
        const locations = [];
        let menu = currentMenu;

        // 현재 메뉴부터 최상위 부모까지 역순으로 추적
        while (menu) {
            locations.unshift({
                name: menu.menuNm,
                url: menu.menuUrl,
                level: menu.menuLv
            });

            // 부모 메뉴 찾기
            if (menu.upMenuOid) {
                menu = menuData.find(m => m.menuOid === menu.upMenuOid);
            } else {
                menu = null;
            }
        }

        return locations;
    },

    /**
     * location 요소 생성
     */
    renderLocation(locations) {
        const $locationUl = $('#admin_location');

        locations.forEach((item, index) => {
            const isLast = index === locations.length - 1;

            if (isLast) {
                // 마지막 항목(현재 페이지)은 링크 없이
                $locationUl.append(`<li>${item.name}</li>`);
            } else {
                // 부모 메뉴는 링크 포함
                const href = item.url || 'javascript:;';
                $locationUl.append(`<li><a href="${href}">${item.name}</a></li>`);
            }
        });
    }
};

$(async function() {
    await sidebar.init();
    await location_menu.init();
});