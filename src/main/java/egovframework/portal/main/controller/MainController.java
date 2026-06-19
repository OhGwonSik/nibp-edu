package egovframework.portal.main.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import egovframework.common.auth.domain.BaseUser;
import egovframework.common.dto.ApiResponse;
import egovframework.portal.main.domain.CardResponseDTO;
import egovframework.portal.main.domain.CourseResponseDTO;
import egovframework.portal.main.domain.EduResponseDTO;
import egovframework.portal.main.domain.NoticeResponseDTO;
import egovframework.portal.main.domain.VideoResponseDTO;
import egovframework.portal.main.service.MainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class MainController {
	private final MainService mainService;

	@GetMapping("/common/main/course/course-list")
	public ResponseEntity<ApiResponse<List<CourseResponseDTO>>> selectMainCourseList() {
		List<CourseResponseDTO> courseList = mainService.selectMainCourseList();
		return ResponseEntity.ok(ApiResponse.success(courseList));

	}

	@GetMapping("/user/main/course/user-list")
	public ResponseEntity<ApiResponse<List<CourseResponseDTO>>> selectUserCourseList(@AuthenticationPrincipal BaseUser user) {
		Long userOid = user.getUserOid();
		List<CourseResponseDTO> userCourseList = mainService.selectUserCourseList(userOid);
		return ResponseEntity.ok(ApiResponse.success(userCourseList));
	}

	@GetMapping("/common/main/board/notice-list")
	public ResponseEntity<ApiResponse<List<NoticeResponseDTO>>> selectNoticePostList() {
		List<NoticeResponseDTO> noticePostList = mainService.selectNoticePostList();
		return ResponseEntity.ok(ApiResponse.success(noticePostList));
	}

	@GetMapping("/common/main/board/cardnews-list")
	public ResponseEntity<ApiResponse<List<CardResponseDTO>>> selectCardNewsPostList() {
		List<CardResponseDTO> cardNewsPostList = mainService.selectCardNewsPostList();
		return ResponseEntity.ok(ApiResponse.success(cardNewsPostList));
	}

	@GetMapping("/common/main/board/video-list")
	public ResponseEntity<ApiResponse<List<VideoResponseDTO>>> selectVideoPostList() {
		List<VideoResponseDTO> videoPostList = mainService.selectVideoPostList();
		return ResponseEntity.ok(ApiResponse.success(videoPostList));
	}

	@GetMapping("/common/main/board/edu-list")
	public ResponseEntity<ApiResponse<List<EduResponseDTO>>> selectEduPostList() {
		List<EduResponseDTO> eduPostList = mainService.selectEduPostList();
		return ResponseEntity.ok(ApiResponse.success(eduPostList));
	}
}
