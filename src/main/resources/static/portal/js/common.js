//GNB
$(function () {
    const $items = $('.gnb_wrap > ul > li');
    const close = () => $items.removeClass('on').find('.depth_2').hide();

    // 클릭 시 아코디언 토글 (menu01~menu06 공통)
    $items.children('a').on('mouseenter focus click', function (e) {
        e.preventDefault();
        const $li = $(this).parent();

        if ($li.hasClass('on')) {
            // 이미 열려 있으면 닫기
            $li.removeClass('on').find('.depth_2').hide();
        } else {
            // 다른 메뉴들 닫고, 현재 메뉴만 열기
            close();
            $li.addClass('on').find('.depth_2').show();
        }
    });

    // 영역 벗어나면 전부 닫기
    $('.gnb_wrap').on('mouseleave', close);

    // menu06 depth_2 마지막 a에서 Tab → 모두 닫기 (접근성)
    $('.menu06 .depth_2 a:last').on('keydown', e => {
        if (e.key === 'Tab' && !e.shiftKey) close();
    });
});

// 서브메뉴
/*$(function () {
    const selector = '.sub_depth1 > a, .sub_depth2 > div > a, .sub_depth3 > div > a';

    // 메뉴 열기/닫기
    $(selector).on('click', function (e) {
        e.preventDefault();

        const $ul = $(this).next('ul');

        // 다른 메뉴 닫기
        $('.sub_nav ul').not($ul).slideUp();

        // 현재 메뉴만 토글
        $ul.slideToggle();
    });

    // 포커스가 sub_nav 영역을 벗어나면 닫기
    $('.sub_nav').on('focusout', function (e) {
        setTimeout(() => {
            // 새로 포커스된 요소
            const active = document.activeElement;

            // sub_nav 내부를 벗어난 경우만 닫기
            if (!$(active).closest('.sub_nav').length) {
                $('.sub_nav ul').slideUp();
            }
        }, 0);
    });

    // 마우스로 sub_nav 밖 클릭 시 닫기
    $(document).on('click', function (e) {
        if (!$(e.target).closest('.sub_nav').length) {
            $('.sub_nav ul').slideUp();
        }
    });
});*/

// 모바일 메뉴
$('.m_menu').click(function () {
    $(this).toggleClass('off');
    $('.gnb_wrap').slideToggle(function () {
        // gnb가 완전히 닫힌 경우
        if (!$(this).is(':visible')) {
            $('body').css('overflow', 'auto');
        }
    });

    // gnb 열릴 때는 스크롤 막기
    if (!$(this).hasClass('off')) {
        $('body').css('overflow', 'hidden');
    }
});

// 사이즈 초기화
$(window).resize(function () {
    $('.gnb_wrap').removeAttr("style");
    $('.m_menu').removeClass("off");
    $('body').css("overflow", "auto"); // 스크롤 복원
});

//검색영역
$(function () {

    // search 버튼 클릭 → 열기
    $('.search > a').on('click', function (e) {
        e.stopPropagation();
        $('.search_layer_wrap').slideDown(200);
    });

    // close_search 클릭/Enter → 닫고 포커스 다시 search 버튼으로
    $('.close_search').on('click keydown', function (e) {
        if (e.type === 'click' || e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            $('.search_layer_wrap').slideUp(200, function () {
                $('.search > a').focus();
            });
        }
    });

    // 레이어 내부 클릭 시 닫힘 방지
    $('.search_layer_wrap').on('click', function (e) {
        e.stopPropagation();
    });

});

// 전체메뉴
$(function () {

    // 전체메뉴 열기
    $('.all_menu > a').on('click', function (e) {
        e.stopPropagation();
        $(".all_menu_layer").css('display', 'flex');
        $('body').css("overflow", "hidden");
    });

    // 닫기 버튼
    $('.close_sitemap').on('click keydown', function (e) {

        // Enter 또는 Space로 닫은 경우
        if (e.type === 'click' || e.key === 'Enter' || e.key === ' ') {

            e.preventDefault();

            // 레이어 닫기
            $(".all_menu_layer").css('display', 'none');
            $('body').css("overflow", "auto");

            // 🔥 포커스를 다시 전체메뉴 버튼으로 이동
            $('.all_menu > a').focus();
        }
    });

});

//메인 탭메뉴
$(function () {

    // 메인 탭(.main_tab_wrap) + 언론동향 탭(.press_tab_wrap) 공통 처리
    $('.main_tab_wrap a, .press_tab_wrap a').on('click', function (e) {
        e.preventDefault();

        // 현재 클릭된 탭이 속한 그룹(랩퍼) 찾기
        var $group = $(this).closest('.main_tab_wrap, .press_tab_wrap');

        // 해당 그룹 안의 탭/내용만 초기화
        $group.find('a').removeClass('on');
        $group.find('.tab_cont_inner, .press_cont').hide();

        // 클릭한 탭 on + 형제 패널만 열기
        $(this).addClass('on');
        $(this).siblings('.tab_cont_inner, .press_cont').show();
    });

});

/*관련사이트*/
$(function () {

    const $box = $(".related_link");
    const $btn = $box.find("> a");
    const $panel = $box.find("> span");

    // 버튼 클릭 → 열고 닫기
    $btn.on("click", function (e) {
        e.preventDefault();
        $panel.slideToggle();
    });

    // 영역 밖 클릭 → 닫기
    $(document).on("click", function (e) {
        if (!$(e.target).closest($box).length) $panel.slideUp();
    });

    // Tab 이동 시 패널 밖으로 나가면 닫기
    $box.find("a, button, input, span, [tabindex]").on("keydown", function (e) {
        if (e.key === "Tab" && !e.shiftKey) {
            const $focusables = $box.find("a,button,input,[tabindex]:not([tabindex='-1'])");
            if (e.target === $focusables.last()[0]) $panel.slideUp();
        }
    });

});

//테이블 스크롤
$('.table_type, .scroll_img').on('click', function () {
    $('.scroll_img').css('display', 'none');
});

////////////////////////////////////////////////////////////////////////////////////// 팝업 시작

let rootOpenerBtn = null;   // 처음 팝업을 띄운 버튼 저장

// 팝업 열기
$('.open_popup').on('click', function (e) {
    e.preventDefault();

    const popupId = $(this).data('popup');
    const $popup = $('#' + popupId);
    const $wrap = $popup.find('.popup_wrap');

    // 처음 팝업만 root 저장
    if (!rootOpenerBtn) {
        rootOpenerBtn = this;
    }

    // popup_wrap에 tabindex 자동 생성
    if (!$wrap.attr('tabindex')) {
        $wrap.attr('tabindex', '-1');
    }

    // 팝업 open
    $popup.fadeIn(200, function () {
        $wrap.focus(); // popup_wrap에 바로 포커스 이동
    });

    $('.bg_overlay').fadeIn(200);
});

// 팝업 닫기 → 모든 팝업 닫기
$('.pop_close, .my_close').on('click', function (e) {
    e.preventDefault();

    // 열려있는 모든 팝업 닫기
    $('.layer_popup:visible').fadeOut(200);
    $('.bg_overlay').fadeOut(200);

    // 처음 팝업을 열었던 버튼으로 포커스 복귀
    if (rootOpenerBtn) {
        $(rootOpenerBtn).focus();
        rootOpenerBtn = null;  // 초기화(다음 팝업 시퀀스를 위해)
    }
});

////////////////////////////////////////////////////////////////////////////////////// 팝업 닫기

document.addEventListener('DOMContentLoaded', function () {

    document.querySelectorAll('.file_upload').forEach(function (wrap) {

        const fileInput = wrap.querySelector('input[type="file"]');
        const fileTxt = wrap.querySelector('.file_txt');
        const fileLabel = wrap.querySelector('label'); // ★ label 요소

        // 파일 선택 시 이름 표시
        fileInput.addEventListener('change', function () {
            if (this.files && this.files.length > 0) {
                fileTxt.textContent = this.files[0].name;
            } else {
                fileTxt.textContent = '파일첨부';
            }
        });

        //label에 .focus 추가
        fileInput.addEventListener('focus', function () {
            fileLabel.classList.add('focus');
        });

        //label에서 .focus 제거
        fileInput.addEventListener('blur', function () {
            fileLabel.classList.remove('focus');
        });

    });

})


////////////////////////////////////////////////////////////////////////////////////// 접근성을 위한 프린트 레이어 부분
document.addEventListener('DOMContentLoaded', () => {
    const btn = document.getElementById('printOpenBtn');
    const list = document.getElementById('printOpenList');
    const box = document.querySelector('.print_open');

    // 요소 없으면 추가 이벤트 바인딩 중단 → 에러 방지
    if (!btn || !list || !box) {
        // console.warn('printOpenBtn 또는 printOpenList 또는 print_open 요소가 존재하지 않습니다.');
        return;
    }

    const open = () => {
        list.hidden = false;
        btn.setAttribute('aria-expanded', 'true');
    };
    const close = () => {
        list.hidden = true;
        btn.setAttribute('aria-expanded', 'false');
    };

    // 클릭 시 항상 열기
    btn.addEventListener('click', e => {
        e.preventDefault();
        open();
    });

    btn.addEventListener('focus', open);

    box.addEventListener('focusout', e => {
        if (e.relatedTarget && !box.contains(e.relatedTarget)) close();
    });

    box.addEventListener('keydown', e => {
        if (e.key === 'Escape') {
            close();
            btn.focus();
        }
    });

    document.addEventListener('click', e => {
        if (!box.contains(e.target)) close();
    });
});

