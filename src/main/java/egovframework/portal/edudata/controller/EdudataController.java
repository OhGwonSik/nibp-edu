package egovframework.portal.edudata.controller;

import com.github.pagehelper.PageInfo;
import egovframework.common.dto.ApiResponse;
import egovframework.portal.edudata.dto.EduDataFilter;
import egovframework.portal.edudata.service.EdudataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/common/edudata")
@RequiredArgsConstructor
@Slf4j
public class EdudataController {

    private final EdudataService edudataService;

    /**
     * Notice 게시판 게시글 목록 조회
     *
     * @param filter NoticeFilter
     * @return ResponseEntity<ApiResponse<PageInfo<?>>>
     */
    @GetMapping("/list/filter")
    public ResponseEntity<ApiResponse<PageInfo<?>>> selectEduDataPostListWithFilter(@ModelAttribute EduDataFilter filter) {
        PageInfo<?> noticePostList = edudataService.selectEduDataPostListWithFilter(filter);
        return ResponseEntity.ok(ApiResponse.success(noticePostList));
    }
}