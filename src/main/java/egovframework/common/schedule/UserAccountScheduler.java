package egovframework.common.schedule;

import egovframework.common.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
// @Component
@RequiredArgsConstructor
public class UserAccountScheduler {
    private final AuthService authService;

    /**
     * 휴면 계정 처리 스케줄러.
     * 마지막 로그인 시간이 2년 이상 지난 사용자의 계정을 휴면 처리 (user_stts = 'EXPIRED') 합니다.
     * 기능 미사용으로 disable 처리
     */
    // @Scheduled(cron = "0 0 2 * * ?")// 매일 새벽 2시
    public void expireDormantAccounts() {
        log.info("Starting dormant account expiration job.");
        try {
            authService.expireDormantAccounts();
        } catch (Exception e) {
            log.error("Error during dormant account expiration job.", e);
        }
        log.info("Finished dormant account expiration job.");
    }
}
