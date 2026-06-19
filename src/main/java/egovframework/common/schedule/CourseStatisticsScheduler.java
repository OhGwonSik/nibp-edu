package egovframework.common.schedule;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import egovframework.admin.admin700.service.Admin702Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class CourseStatisticsScheduler {
    private final Admin702Service admin702Service;

    /**
     * 교육과정 통계 처리 스케줄러.
     * 매일 00시에 실행되는 교육과정 통계 배치 작업.
     * 종료된 교육과정을 조회하여 통계 데이터를 생성.
     * 통계 이후 바뀔 수도 있어 upsert
     */
    @Scheduled(cron = "0 0 0 * * *")  // 매일 00:00
    public void executeCourseStatisticsBatch() {
        log.info("[CourseStatisticsBatch] Start course statistics batch job.");

        try {
        	admin702Service.executeCourseStatisticsBatch();
            log.info("[CourseStatisticsBatch] Course statistics batch job completed successfully.");
        } catch (Exception e) {
            log.error("[CourseStatisticsBatch] Error occurred during course statistics batch job.", e);
        }

        log.info("[CourseStatisticsBatch] End course statistics batch job.");
    }
}
