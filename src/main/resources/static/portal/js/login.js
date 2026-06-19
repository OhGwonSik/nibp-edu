const portal_login = {

    /**
     * 상태
     */
    state: {
        portalIdStorageKey: "pN8K4XTvZR"
    },

    /**
     * 초기 로드
     */
    init: function () {
        const _this = this;

        // 디버깅: 쿼리 파라미터 확인
        const urlParams = new URLSearchParams(window.location.search);
        const returnUrl = urlParams.get('returnUrl');

        _this.loadSavedId();
        _this.initEvent();
        // _this.setInitialFocus();
    },

    /**
     * 이벤트 바인딩
     */
    initEvent: function () {
        const _this = this;

        // 로그인 버튼 클릭 이벤트
        document.getElementById('btn_portal_login').addEventListener('click', function(e) {
            e.preventDefault();
            _this.fnLogin();
        });

        // 회원가입 버튼 클릭 이벤트
        const joinBtn = document.getElementById('btn_portal_join');
        if(joinBtn){
            document.getElementById('btn_portal_join').addEventListener('click', function(e) {
                e.preventDefault();
                location.href = contextPath + '/signup/terms';
            });
        }

        // Enter 키 처리 - 아이디 입력란
        document.getElementById('portal_user_id').addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                document.getElementById('portal_user_pw').focus();
            }
        });

        // Enter 키 처리 - 비밀번호 입력란
        document.getElementById('portal_user_pw').addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                _this.fnLogin();
            }
        });
    },

    /**
     * 에러 메시지 숨김
     */
    hideError: function() {
        const errorElement = document.getElementById('error_message');
        errorElement.classList.remove('show');
        errorElement.classList.add('none');
    },

    /**
     * 저장된 아이디 불러오기
     */
    loadSavedId: function() {
        const _this = this;
        const savedId = localStorage.getItem(_this.state.portalIdStorageKey);
        const rememberChk = document.getElementById('portal_save_id');

        if (savedId) {
            try {
                // Base64 디코딩
                document.getElementById('portal_user_id').value = atob(savedId);
                rememberChk.checked = true;
            } catch (e) {
                // 디코딩 실패 시 저장된 값 삭제
                localStorage.removeItem(_this.state.portalIdStorageKey);
            }
        }
    },

    /**
     * 초기 포커스 설정
     */
    // setInitialFocus: function() {
    //     // /main 페이지에서는 접근성을 위해 자동 포커스 이동하지 않음
    //     if (window.location.pathname === contextPath + '/main' || window.location.pathname === '/main') {
    //         return;
    //     }

    //     const userId = document.getElementById('portal_user_id').value;
    //     if (userId) {
    //         document.getElementById('portal_user_pw').focus();
    //     } else {
    //         document.getElementById('portal_user_id').focus();
    //     }
    // },

    /**
     * 로그인 처리
     * @param {boolean} force - 강제 로그인 여부 (기존 세션 종료)
     */
    fnLogin: async function(force = false) {
        const _this = this;
        const portalUserId = document.getElementById('portal_user_id').value.trim();
        const password = document.getElementById('portal_user_pw').value.trim();
        const loginButton = document.getElementById('btn_portal_login');
        const signupButton = document.getElementById('btn_portal_join');
        const rememberChk = document.getElementById('portal_save_id');

        // 유효성 검사
        if (!portalUserId) {
            uiCommon.fnShowAlertModal('아이디를 입력하세요.');
            document.getElementById('portal_user_id').focus();
            return;
        }

        if (!password) {
            uiCommon.fnShowAlertModal('비밀번호를 입력하세요.');
            document.getElementById('portal_user_pw').focus();
            return;
        }

        // 에러 메시지 숨김
        _this.hideError();

        // 로딩 상태 표시
        loginButton.disabled = true;
        loginButton.classList.add('loading');

        try {
            // force 파라미터를 쿼리스트링으로 전달
            const url = force ? contextPath + '/auth/login?force=true' : contextPath + '/auth/login';
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    userId: portalUserId,
                    password: password
                }),
                credentials: 'include'
            });

            const data = await response.json();

            if (response.ok) {
                // 로그인 성공 시 아이디 저장 처리
                if (rememberChk.checked) {
                    // Base64 인코딩하여 저장
                    localStorage.setItem(_this.state.portalIdStorageKey, btoa(portalUserId));
                } else {
                    localStorage.removeItem(_this.state.portalIdStorageKey);
                }

                // 로그인 성공 - 이전 페이지로 리다이렉트
                // 1. URL 쿼리 파라미터에서 returnUrl 확인
                const urlParams = new URLSearchParams(window.location.search);
                const returnUrlFromQuery = urlParams.get('returnUrl');

                // 2. sessionStorage에서 returnUrl 확인
                const returnUrlFromStorage = sessionStorage.getItem('returnUrl');

                // 3. 우선순위: 쿼리 파라미터 > sessionStorage > 기본값(/main)
                const returnUrl = returnUrlFromQuery || returnUrlFromStorage || contextPath + '/main';

                // sessionStorage 정리
                sessionStorage.removeItem('returnUrl');

                window.location.href = returnUrl;
            } else {
                // 409 Conflict - 세션 충돌 (다른 기기에서 이미 로그인됨)
                if (response.status === 409) {
                    const message = data.data?.message || '다른 기기에서 이미 로그인되어 있습니다.\n기존 세션을 종료하고 로그인하시겠습니까?';
                    uiCommon.fnShowConfirmModal(
                        message,
                        function () {
                            // 확인: 강제 로그인 시도
                            uiCommon.fnHideConfirmModal();
                            _this.fnLogin(true);
                        },
                        function () {
                            // 취소: 모달 닫기
                            uiCommon.fnHideConfirmModal();
                        }
                    );
                    return;
                }

                if (response.status === 423) {
                    uiCommon.fnShowAlertModal(
                        data.message || '로그인 실패 횟수를 초과하여 계정이 잠겼습니다.\n비밀번호 초기화를 진행해주세요.',
                        function () {
                            // 사용자가 모달 확인 버튼 누른 뒤에 이동
                            window.location.href = contextPath + '/reset_pwd';
                        }
                    );
                    return;
                }
                // 로그인 실패 - 에러 메시지 표시
                uiCommon.fnShowAlertModal(data.message || '아이디 또는 비밀번호가 올바르지 않습니다.');
            }
        } catch (error) {
            console.error('로그인 실패:', error);
            uiCommon.fnShowAlertModal('서버와의 통신 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.');
        } finally {
            // 로딩 상태 해제
            loginButton.disabled = false;
            loginButton.classList.remove('loading');
        }
    }
}