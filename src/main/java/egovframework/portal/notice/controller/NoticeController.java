package egovframework.portal.notice.controller;

import com.github.pagehelper.PageInfo;
import egovframework.common.dto.ApiResponse;
import egovframework.portal.notice.dto.NoticeFilter;
import egovframework.portal.notice.service.NoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/common/notice")
public class NoticeController {
    private final NoticeService noticeService;

    /**
     * Notice 게시판 게시글 목록 조회
     *
     * @param filter NoticeFilter
     * @return ResponseEntity<ApiResponse<PageInfo<?>>>
     */
    @GetMapping("/list/filter")
    public ResponseEntity<ApiResponse<PageInfo<?>>> selectNoticePostListWithFilter(@ModelAttribute NoticeFilter filter) {
        PageInfo<?> noticePostList = noticeService.selectNoticePostListWithFilter(filter);
        return ResponseEntity.ok(ApiResponse.success(noticePostList));
    }
}
