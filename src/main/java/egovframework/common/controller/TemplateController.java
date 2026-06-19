package egovframework.common.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.github.pagehelper.PageInfo;

import egovframework.admin.admin200.domain.Admin202DTO;
import egovframework.admin.admin200.service.Admin202Service;
import egovframework.admin.admin500.domain.Admin502VO;
import egovframework.admin.admin500.service.Admin502Service;
import egovframework.admin.admin900.domain.Admin901FilterDTO;
import egovframework.admin.admin900.domain.Admin901VO;
import egovframework.admin.admin900.service.Admin901Service;
import egovframework.common.annotation.CheckMenuAccess;
import egovframework.common.annotation.CheckPortalBoardAccess;
import egovframework.common.auth.domain.BaseUser;
import egovframework.common.dto.BoardRequestDto;
import egovframework.common.dto.CardNewsPostRequestDto;
import egovframework.common.dto.EduDataPostRequestDto;
import egovframework.common.dto.NoticePostRequestDto;
import egovframework.common.dto.QnaPostRequestDto;
import egovframework.common.dto.VideoPostRequestDto;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.util.SecurityUtil;
import egovframework.portal.board.domain.BoardFilter;
import egovframework.portal.board.dto.BoardCommentDTO;
import egovframework.portal.board.dto.BoardDTO;
import egovframework.portal.board.dto.BoardPostDTO;
import egovframework.portal.board.service.BoardService;
import egovframework.portal.cardnews.dto.CardnewsDTO;
import egovframework.portal.cardnews.dto.CardnewsFilter;
import egovframework.portal.cardnews.service.CardnewsService;
import egovframework.portal.code.service.CodeService;
import egovframework.portal.edudata.dto.EdudataDTO;
import egovframework.portal.edudata.service.EdudataService;
import egovframework.portal.faq.service.FaqService;
import egovframework.portal.menu.domain.PortalMenuDto;
import egovframework.portal.menu.service.MenuService;
import egovframework.portal.notice.dto.NoticeDTO;
import egovframework.portal.notice.dto.NoticeFilter;
import egovframework.portal.notice.service.NoticeService;
import egovframework.portal.qna.dto.QnaDTO;
import egovframework.portal.qna.dto.QnaFilter;
import egovframework.portal.qna.service.QnaService;
import egovframework.portal.video.dto.VideoDTO;
import egovframework.portal.video.dto.VideoFilter;
import egovframework.portal.video.service.VideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @ClassName : TemplateController.java
 * @Description : template 이동 controller
 *
 * @author : tspark
 * @since : 2025. 10. 24
 * @version : 1.0
 *
 *
 * << 개정이력(Modification Information) >>
 *
 *   수정일              수정자               수정내용
 *  -------------  ------------   ---------------------
 *   2025. 10. 24    tspark               최초 생성
 *   2025. 10. 27    tspark               주소 수정 및 페이지 접근 추가
 *   2025. 11. 25    tspark               게시판 관련 컨트롤러 추가
 *
 *
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class TemplateController {
    private final MenuService menuService;
    private final BoardService boardService;
    private final NoticeService noticeService; // 공지사항
    private final FaqService faqService;
    private final QnaService qnaService; // Q&A
    private final VideoService videoService;
    private final EdudataService edudataService;
    private final CardnewsService cardnewsService;
    private final CodeService codeService;
    private final Admin202Service admin202Service; // 교육 신청 관리
    private final Admin901Service admin901Service;           // 안내 메일 발송
    private final Admin502Service admin502Service;    // 설문 결과


    @Value("${server.servlet.context-path}")
    private String contextPath;

    /* 일반 로그인 페이지 */
    @GetMapping("/login")
    public String goLoginPage() {
        return "portal/login";
    }

    /* 일반 메인 */
    @GetMapping({ "/", "/main" })
    public String goMainPage(Model model) {
        return "portal/main";
    }

    /* 일반 아이디 비밀번호 찾기 페이지 */
    @GetMapping("/find_id_pwd")
    public String goFindIdPwdPage(@AuthenticationPrincipal BaseUser principal) {
        if (principal != null) {
            return "redirect:/main";
        }
        return "portal/find_id_pwd";
    }

    /* 일반 비밀번호 재설정 페이지 */
    @GetMapping("/reset_pwd")
    public String resetPwdPage(@AuthenticationPrincipal BaseUser principal,
                               HttpSession session) {

        // 1) 이미 로그인된 상태라면 reset_pwd로 진입 못하게 막기
        if (principal != null) {
            return "redirect:/main";
        }

        // 2) 혹시 이전에 남아있던 비번 초기화용 세션값이 있으면 초기화
        session.removeAttribute("PWD_RESET_VERIFIED");
        session.removeAttribute("PWD_RESET_USER_OID");
        session.removeAttribute("PWD_RESET_USER_ID");

        // 3) 실제 비밀번호 재설정 화면 렌더링
        return "portal/reset_pwd";
    }

    /* 일반 회원가입 페이지 */
    @GetMapping("/signup/{targetPage}")
    public String goSignupPage(@PathVariable("targetPage") String targetPage) {
        if(SecurityUtil.getUser() != null) {
            return "redirect:" + ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/main")
                    .toUriString();
        }
        return "portal/signup/" + targetPage;
    }

    /* 관리자 루트 → 메인 리다이렉트 */
    @GetMapping("/admin")
    public String redirectAdminRoot() {
        return "redirect:/admin/main";
    }

    /* 관리자 로그인 페이지 */
    @GetMapping("/admin/login")
    public String goAdminLoginPage() {
        return "admin/login";
    }

    /* 관리자 아이디/비밀번호 찾기 페이지 */
    @GetMapping("/admin/find-id-pwd")
    public String goAdminFindIdPwdPage(@AuthenticationPrincipal BaseUser principal,
                                       HttpSession session) {
        // 이미 로그인된 상태라면 관리자 메인으로 리다이렉트
        if (principal != null) {
            return "redirect:/admin/main";
        }
        // 이전에 남아있던 비번 초기화용 세션값 초기화
        session.removeAttribute("ADMIN_PWD_RESET_VERIFIED");
        session.removeAttribute("ADMIN_PWD_RESET_USER_NO");
        session.removeAttribute("ADMIN_PWD_RESET_USER_ID");
        return "admin/find_id_pwd";
    }

    /* 일반 동적 페이지 */
    @GetMapping("/page/{targetPage}")
    @CheckMenuAccess
    public String goTargetPage(@PathVariable("targetPage") String targetPage, Model model) {
        return "portal/page/" + targetPage;
    }

    // 동적 게시판
    @GetMapping("/board")
    @CheckPortalBoardAccess
    public String goTargetBoardPage(@ModelAttribute BoardRequestDto boardRequestDto, Model model) {
        try {
            PortalMenuDto targetBoardMenu = menuService.selectBoardMenuDetail(boardRequestDto); // 게시판 메뉴 정보
            if(targetBoardMenu == null){
                throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"게시판 조회 오류 발생");
            }

            BoardDTO targetBoard = boardService.selectBoard(boardRequestDto); // 게시판 설정 정보

            if(targetBoard == null){
                throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"게시판 조회 오류 발생");
            }

            if(targetBoardMenu != null && targetBoard != null) {
                BoardFilter filter = BoardFilter.builder()
                                                .page(1) // 첫 페이지 고정
                                                .size(targetBoard.getPageCnt())
                                                .build();
                PageInfo<?> boardPostList = boardService.selectBoardPostListWithFilter(boardRequestDto, filter); // 게시판 글 리스트
                model.addAllAttributes(
                    Map.of("boardInfo", targetBoard, "boardPostList", boardPostList)
                );
            }
            return "portal/board" + "/" + targetBoardMenu.getMenuPage(); // 조회 후 해당 템플릿 이동
        } catch (Exception e) {
            e.printStackTrace();
            return "/error";
        }
    }

    // 동적 게시글
    @GetMapping("/board/post")
    @CheckPortalBoardAccess
    public String goTargetBoardPost(@ModelAttribute BoardRequestDto boardRequestDto, Model model, HttpSession session) {
        // 게시판 메뉴 정보 조회
        PortalMenuDto targetBoardMenu = menuService.selectBoardMenuDetail(boardRequestDto);
        if (targetBoardMenu == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시판 조회 오류 발생");
        }
        
        BoardDTO targetBoard = boardService.selectBoard(boardRequestDto); // 게시판 설정 정보

        if(targetBoard == null){
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"게시판 조회 오류 발생");
        }            

        // 게시글 상세 정보 조회 (단일 게시글)
        BoardPostDTO post = boardService.selectBoardPostDetail(boardRequestDto);
        if (post == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다.");
        }

        // 비공개글 접근 권한 검증
        /*if ("Y".equals(post.getPrvtPstYn())) {
            @SuppressWarnings("unchecked")
            Set<Long> authenticatedPosts = (Set<Long>) session.getAttribute("authenticatedPosts");
            if (authenticatedPosts == null || !authenticatedPosts.contains(post.getBbsPstOid())) {
                throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "비공개글 접근 권한이 없습니다.");
            }
        }*/

        // 첨부파일 조회 (업로드 허용 개수가 0개 이상일 때만 조회)
        if (targetBoard.getFileUldCnt() != null && targetBoard.getFileUldCnt() > 0) {
        	FileDTO fileDTO = new FileDTO();
        	fileDTO.setTblOid(post.getBbsPstOid());
        	fileDTO.setTblNm("bbs_pst");
            List<FileDTO> fileList = boardService.selectBoardAttachList(fileDTO);
            if (fileList != null && !fileList.isEmpty()) {
                model.addAttribute("fileList", fileList);
            }
        }

        // 댓글 조회 (설정 체크: 댓글 여부가 'Y'일 때만 조회)
        if ("Y".equals(targetBoard.getCmntPsbltyYn())) {
            List<BoardCommentDTO> commentList = boardService.selectBoardCommentList(post);
            if (commentList != null && !commentList.isEmpty()) {
                model.addAttribute("commentList", commentList);
            }
        }
        
        // 이전글/다음글 조회 (설정 체크: prev_next_expsr_yn이 'Y'일 때만 조회)
        if ("Y".equals(targetBoard.getPrevNextExpsrYn())) {
            BoardPostDTO prevBoardPost = boardService.selectPrevBoardPost(post);
            
            BoardPostDTO nextBoardPost = boardService.selectNextBoardPost(post);
            
            model.addAttribute("prevBoardPost", prevBoardPost);
            model.addAttribute("nextBoardPost", nextBoardPost);
        }     

        // Model에 게시글 정보 추가
        model.addAttribute("boardInfo", targetBoard); // 게시판 정보 추가
        model.addAttribute("post", post); // 단일 게시글 정보 추가

        // 5. 동적 템플릿 반환 (게시판 메뉴 페이지명 + "_post")
        return "portal/board/" + targetBoardMenu.getMenuPage() + "_post"; // 탬플릿에 맞는 post 페이지 가져옴
    }
    
    // 동적 게시글
    @GetMapping("/board/write")
    @CheckPortalBoardAccess
    public String goTargetBoardPostWrite(@ModelAttribute BoardRequestDto boardRequestDto, Model model, HttpSession session) {
        // 게시판 메뉴 정보 조회
        PortalMenuDto targetBoardMenu = menuService.selectBoardMenuDetail(boardRequestDto);
        if (targetBoardMenu == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시판 조회 오류 발생");
        }
        
        BoardDTO targetBoard = boardService.selectBoard(boardRequestDto); // 게시판 설정 정보

        if(targetBoard == null){
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"게시판 조회 오류 발생");
        }            
        
        model.addAttribute("targetBoardMenu", targetBoardMenu);
        // Model에 게시글 정보 추가
        model.addAttribute("boardInfo", targetBoard); // 게시판 정보 추가
        // Model에 카테고리 목록 추가
        model.addAttribute("ctgryList", codeService.getCodeList(84));

        // 수정 모드인 경우 게시글 데이터 조회
        if (boardRequestDto.getBbsPstOid() != null) {
            BoardPostDTO post = boardService.selectBoardPostDetail(boardRequestDto);
            if (post == null) {
                throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다.");
            }
            model.addAttribute("post", post);
        }

        // 5. 동적 템플릿 반환 (게시판 메뉴 페이지명 + "_write")
        return "portal/board/" + targetBoardMenu.getMenuPage() + "_write"; // 탬플릿에 맞는 post 페이지 가져옴
    }

    // admin 마이페이지
    @GetMapping("/admin/mypage")
    public String goAdminMypage(@RequestParam(value = "error", required = false) String error,
                                Model model) {
        if (error != null && !error.isEmpty()) {
            model.addAttribute("errorMessage", error);
        }
        return "admin/mypage";
    }

    // admin 메인
    @GetMapping("/admin/main")
    public String goAdminMain(
            @AuthenticationPrincipal BaseUser user,
            @RequestParam(value = "error", required = false) String error,
            Model model) {

        // 1. 에러 메시지 처리
        if (error != null && !error.isEmpty()) {
            model.addAttribute("errorMessage", error);
        }

        Integer limitSize =4; // 4개씩 조회
        EgovMap paramMap = new EgovMap();
        paramMap.put("page", 1);          // 1페이지
        paramMap.put("size", limitSize);

        // 2. 대시보드용 데이터 조회 (각 서비스에서 목록 가져오기)

        // 교육 신청 관리
        PageInfo<Admin202DTO> eduInfo = admin202Service.selectAdmin202List(paramMap);
        model.addAttribute("eduList", eduInfo.getList());

        // 안내 메일 템플릿
        Admin901FilterDTO admin901FilterDTO = new Admin901FilterDTO();
        admin901FilterDTO.setPage(1);
        admin901FilterDTO.setSize(limitSize);
        PageInfo<Admin901VO> mailInfo = admin901Service.selectAdmin901List(admin901FilterDTO);
        model.addAttribute("mailList", mailInfo.getList());

        // 설문 결과
        PageInfo<Admin502VO> surveyInfo = admin502Service.selectAdmin502List(paramMap);
        model.addAttribute("surveyList", surveyInfo.getList());

        // 공지사항
        NoticeFilter noticeFilter = new NoticeFilter();
        noticeFilter.setPage(1);
        noticeFilter.setSize(limitSize);
        PageInfo<?> noticeInfo = noticeService.selectNoticePostListWithFilter(noticeFilter);
        model.addAttribute("noticeList", noticeInfo.getList());

        // Q&A
        QnaFilter qnaFilter = new QnaFilter();
        qnaFilter.setPage(1);
        qnaFilter.setSize(limitSize);
        PageInfo<?> qnaInfo = qnaService.selectQnaPostListWithFilter(qnaFilter);
        model.addAttribute("qnaList", qnaInfo.getList());

        return "admin/dashboard";
    }

    // admin 동적 페이지
    @GetMapping("/admin/page/{targetPage}")
    @CheckMenuAccess
    public String goAdminTargetPage(@PathVariable("targetPage") String targetPage, Model model) {
        // 카테고리 목록
        model.addAttribute("ctgryList", codeService.getCodeList(84));
        return "admin/page/" + targetPage;
    }
    
    // admin 동적 게시글관리 페이지
    @GetMapping("/admin/board/{targetPage}")
    @CheckMenuAccess
    public String goAdminBoardPage(@PathVariable("targetPage") String targetPage, @ModelAttribute BoardRequestDto boardRequestDto, Model model) {
    	// 게시판 메뉴 정보 조회
        PortalMenuDto targetBoardMenu = menuService.selectBoardMenuDetail(boardRequestDto);
        if (targetBoardMenu == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시판 조회 오류 발생");
        }
        model.addAttribute("targetBoardMenu", targetBoardMenu);
        BoardDTO targetBoard = boardService.selectBoard(boardRequestDto); // 게시판 설정 정보

        if(targetBoard == null){
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"게시판 조회 오류 발생");
        }

        if(targetBoard != null) {
            BoardFilter filter = BoardFilter.builder()
                                            .page(1) // 첫 페이지 고정
                                            .size(targetBoard.getPageCnt())
                                            .build();
            boardRequestDto.setIsAdmin("Y");
            PageInfo<?> boardPostList = boardService.selectBoardPostListWithFilter(boardRequestDto, filter); // 게시판 글 리스트
            model.addAllAttributes(
                Map.of("boardInfo", targetBoard, "boardPostList", boardPostList)
            );
        }
        return "admin/page/" + targetPage;
    }
    
    // admin 동적 게시글관리 페이지
    @GetMapping("/admin/board/post/{targetPage}")
    @CheckMenuAccess
    public String goAdminBoardPostPage(@PathVariable("targetPage") String targetPage, @ModelAttribute BoardRequestDto boardRequestDto, Model model) {
    	// 게시판 메뉴 정보 조회
        PortalMenuDto targetBoardMenu = menuService.selectBoardMenuDetail(boardRequestDto);
        if (targetBoardMenu == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시판 조회 오류 발생");
        }
        model.addAttribute("targetBoardMenu", targetBoardMenu);
        
        BoardDTO targetBoard = boardService.selectBoard(boardRequestDto); // 게시판 설정 정보

        if(targetBoard == null){
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"게시판 조회 오류 발생");
        }            
        
        // 게시글 상세 정보 조회 (단일 게시글)
        boardRequestDto.setIsAdmin("Y");
        BoardPostDTO post = boardService.selectBoardPostDetail(boardRequestDto);
        if (post == null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다.");
        }

        // 비공개글 접근 권한 검증
        /*if ("Y".equals(post.getPrvtPstYn())) {
            @SuppressWarnings("unchecked")
            Set<Long> authenticatedPosts = (Set<Long>) session.getAttribute("authenticatedPosts");
            if (authenticatedPosts == null || !authenticatedPosts.contains(post.getBbsPstOid())) {
                throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "비공개글 접근 권한이 없습니다.");
            }
        }*/

        // 첨부파일 조회 (업로드 허용 개수가 0개 이상일 때만 조회)
        if (targetBoard.getFileUldCnt() != null && targetBoard.getFileUldCnt() > 0) {
        	FileDTO fileDTO = new FileDTO();
        	fileDTO.setTblOid(post.getBbsPstOid());
        	fileDTO.setTblNm("bbs_pst");
            List<FileDTO> fileList = boardService.selectBoardAttachList(fileDTO);
            if (fileList != null && !fileList.isEmpty()) {
                model.addAttribute("fileList", fileList);
            }
        }

        // 댓글 조회 (설정 체크: 댓글 여부가 'Y'일 때만 조회)
        if ("Y".equals(targetBoard.getCmntPsbltyYn())) {
            List<BoardCommentDTO> commentList = boardService.selectBoardCommentList(post);
            if (commentList != null && !commentList.isEmpty()) {
                model.addAttribute("commentList", commentList);
            }
        }
        
        // 이전글/다음글 조회 (설정 체크: prev_next_expsr_yn이 'Y'일 때만 조회)
        if ("Y".equals(targetBoard.getPrevNextExpsrYn())) {
            BoardPostDTO prevBoardPost = boardService.selectPrevBoardPost(post);
            
            BoardPostDTO nextBoardPost = boardService.selectNextBoardPost(post);
            
            model.addAttribute("prevBoardPost", prevBoardPost);
            model.addAttribute("nextBoardPost", nextBoardPost);
        }     

        // Model에 게시글 정보 추가
        model.addAttribute("boardInfo", targetBoard); // 게시판 정보 추가
        model.addAttribute("post", post); // 단일 게시글 정보 추가
        
        return "admin/page/" + targetPage;
    }    
    
    // admin 동적 게시글관리 페이지
    @GetMapping("/admin/board/write/{targetPage}")
    @CheckMenuAccess
    public String goAdminBoardWritePage(@PathVariable("targetPage") String targetPage, @ModelAttribute BoardRequestDto boardRequestDto, Model model) {
        BoardDTO targetBoard = boardService.selectBoard(boardRequestDto); // 게시판 설정 정보

        if(targetBoard == null){
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,"게시판 조회 오류 발생");
        }
        
        model.addAttribute("boardInfo", targetBoard);
        
        if(targetBoard != null && boardRequestDto.getBbsPstOid() != null) {
            // 게시글 상세 정보 조회 (단일 게시글)
            BoardPostDTO post = boardService.selectBoardPostDetail(boardRequestDto);
            if (post == null) {
                throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다.");
            }
            
            model.addAttribute("post", post);
            
            // 첨부파일 조회 (업로드 허용 개수가 0개 이상일 때만 조회)
            if (targetBoard.getFileUldCnt() != null && targetBoard.getFileUldCnt() > 0) {
            	FileDTO fileDTO = new FileDTO();
            	fileDTO.setTblOid(post.getBbsPstOid());
            	fileDTO.setTblNm("bbs_pst");
                List<FileDTO> fileList = boardService.selectBoardAttachList(fileDTO);
                if (fileList != null && !fileList.isEmpty()) {
                    model.addAttribute("fileList", fileList);
                }
            }            
        }
        return "admin/page/" + targetPage;
    }      

    // 고정) 공지사항 게시판 view
    @GetMapping("/board/notice")
    @CheckPortalBoardAccess(menuCd = "EDUMENU103") // 고정
    public String goNotice(Model model) {
        NoticeFilter filter = NoticeFilter.builder()
                                            .page(1)
                                            .size(15)
                                            .build();
        PageInfo<?> noticePostList = noticeService.selectNoticePostListWithFilter(filter);
        model.addAttribute("NoticePostList", noticePostList);

        return "portal/board/notice";
    }

    // 고정) 공지사항 게시판 게시글
    @GetMapping("/board/notice/post")
    @CheckPortalBoardAccess(menuCd= "EDUMENU103") // 고정
    public String goNoticePost(@ModelAttribute NoticePostRequestDto noticePostDto, Model model) {
        NoticeDTO noticePost = noticeService.selectNoticeById(noticePostDto.getNtcOid());
        model.addAttribute("NoticePost", noticePost);

        return "portal/board/notice_post";
    }

    // 고정) qna 게시판 view
    // post list 초기로드 비활성화 함
    @GetMapping("/board/qna")
    @CheckPortalBoardAccess(menuCd = "EDUMENU303") // 고정
    public String goQna(Model model) {
        // QnaFilter filter = QnaFilter.builder()
        //                                     .page(1)
        //                                     .size(10)
        //                                     .build();
        // 카테고리 목록 조회
        model.addAttribute("QnaCtgryList", codeService.getCodeListByGrpCd("EDU_CATEGORY_TYPE"));
        // PageInfo<?> qnaPostList = qnaService.selectQnaPostListWithFilter(filter);
        // model.addAttribute("QnaPostList", qnaPostList);

        return "portal/board/edu303";
    }

    // 고정) qna 게시판 게시글
    @GetMapping("/board/qna/post")
    @CheckPortalBoardAccess(menuCd= "EDUMENU303") // 고정
    public String goQnaPost(@ModelAttribute QnaPostRequestDto qnaPostDto, Model model) {
    	prepareQnaModel(qnaPostDto, model, true, false);

        return "portal/board/edu303_post";
    }

    // 고정) qna 게시판 게시글
    @GetMapping("/board/qna/write")
    @CheckPortalBoardAccess(menuCd= "EDUMENU303") // 고정
    public String goQnaWrite(@ModelAttribute QnaPostRequestDto qnaPostDto, Model model) {
    	prepareQnaModel(qnaPostDto, model, false, true);
        return "portal/board/edu303_write";
    }

    // 고정) faq 게시판 view
    // post 초기로드 비활성화
    @GetMapping("/board/faq")
    @CheckPortalBoardAccess(menuCd= "EDUMENU302")
    public String goFaq(Model model) {
        // 카테고리 목록 조회
        model.addAttribute("FaqCtgryList", codeService.getCodeListByGrpCd("EDU_CATEGORY_TYPE"));

        // FAQ 목록 조회 (초기값)
        // FaqFilter filter = FaqFilter.builder()
        //                                     .page(1)
        //                                     .size(10)
        //                                     .build();
        // PageInfo<?> faqPostList = faqService.selectFaqPostListWithFilter(filter);
        // model.addAttribute("FaqPostList", faqPostList);

        return "portal/board/faq";
    }

    // 고정) 교육자료 게시판 view
    // post 초기로드 비활성화
    @GetMapping("/board/edudata")
    @CheckPortalBoardAccess(menuCd = "EDUMENU301") // 고정
    public String goEdudata(Model model) {
        // EduDataFilter filter = EduDataFilter.builder()
        //                                     .page(1)
        //                                     .size(10)
        //                                     .build();
        // 카테고리 목록 조회
        model.addAttribute("EduDataCtgryList", codeService.getCodeListByGrpCd("EDU_CATEGORY_TYPE"));

        // PageInfo<?> eduDataPostList = edudataService.selectEduDataPostListWithFilter(filter);
        // model.addAttribute("EduDataPostList", eduDataPostList);
        return "portal/board/edudata";
    }

    // 고정) 교육자료 게시판 게시글
    @GetMapping("/board/edudata/post")
    @CheckPortalBoardAccess(menuCd = "EDUMENU301") // 고정
    public String goEdudataPost(@ModelAttribute EduDataPostRequestDto eduDataPostDto, Model model) {

    	EdudataDTO EduDataPost = edudataService.selectEdudataDetail(eduDataPostDto.getEduDataOid());
        model.addAttribute("eduDataPost", EduDataPost);
        return "portal/board/edudata_post";
    }

    // 고정) 미디어 게시판 view
    @GetMapping("/board/media")
    @CheckPortalBoardAccess(menuCd = "EDUMENU304") // 고정
    public String goMedia(Model model) {
        return "portal/board/media";
    }

    // 고정) 카드뉴스 게시판 view
    @GetMapping("/board/cardnews")
    @CheckPortalBoardAccess(menuCd = "EDUMENU104") // 고정
    public String goCardnews(Model model) {
        CardnewsFilter filter = CardnewsFilter.builder()
                .page(1)
                .size(10)
                .build();
        PageInfo<?> cardnewsPostList = cardnewsService.selectCardnewsPostListWithFilter(filter);
        model.addAttribute("CardNewsPostList", cardnewsPostList);
        return "portal/board/cardnews";
    }

    // 고정) 카드뉴스 게시판 게시글
    @GetMapping("/board/cardnews/post")
    @CheckPortalBoardAccess(menuCd = "EDUMENU104") // 고정
    public String goCardnewsPost(@ModelAttribute CardNewsPostRequestDto cardNewsPostDto, Model model) {
        CardnewsDTO cardnewsPost = cardnewsService.selectCardnewsById(cardNewsPostDto.getCardNewsOid());
        model.addAttribute("CardNewsPost", cardnewsPost);

        return "portal/board/cardnews_post";
    }

    // 고정) 동영상 게시판 view
    @GetMapping("/board/video")
    @CheckPortalBoardAccess(menuCd = "EDUMENU105") // 고정
    public String goVideo(Model model) {
        VideoFilter filter = VideoFilter.builder()
                                            .page(1)
                                            .size(10)
                                            .build();
        PageInfo<?> videoPostList = videoService.selectVideoPostListWithFilter(filter);
        model.addAttribute("VideoPostList", videoPostList);
        return "portal/board/video";
    }

    // 고정) 동영상 게시판 게시글
    @GetMapping("/board/video/post")
    @CheckPortalBoardAccess(menuCd = "EDUMENU105") // 고정
    public String goVideoPost(@ModelAttribute VideoPostRequestDto videoPostDto, Model model) {
        VideoDTO videoPost = videoService.selectVideoById(videoPostDto.getVdoOid());
        model.addAttribute("VideoPost", videoPost);

        return "portal/board/video_post";
    }
    
    /**
     * 고정 Q&A 공통 데이터 조회 및 권한 검증
     */
    private void prepareQnaModel(QnaPostRequestDto dto, Model model, boolean isPostDetail, boolean isWrite) {
        // 1. 상세 조회 또는 수정 모드일 때 데이터 조회
        if (isPostDetail || (isWrite && dto.getQnaOid() != null)) {
            QnaDTO post = qnaService.selectQnaById(dto.getQnaOid());
            if (post == null) throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다.");
            
            // 2. 비밀글 접근 권한 검증 (상세보기 시)
            if (isPostDetail && "Y".equals(post.getPrvtPstYn())) {
                HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                BaseUser user = null;
                if (authentication != null && authentication.getPrincipal() instanceof BaseUser) {
                    user = (BaseUser) authentication.getPrincipal();
                }

                // 관리자 여부
                boolean isAdmin = user != null && user.getAuthorities().stream()
                        .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
                
                // 본인 글 여부 (로그인 사용자 기준)
                boolean isOwner = user != null && post.getUserId() != null && user.getUserId().equals(post.getUserId());

                // 세션 인증 여부 (비인증 사용자가 비밀번호 모달을 통해 인증한 경우)
                HttpSession session = request.getSession();
                @SuppressWarnings("unchecked")
                Map<Long, LocalDateTime> allowedQnaMap = (Map<Long, LocalDateTime>) session.getAttribute("QNA_POST_ACCESS_ALLOW");
                
                boolean isSessionValid = allowedQnaMap != null && allowedQnaMap.containsKey(post.getQnaOid()) && 
                                         allowedQnaMap.get(post.getQnaOid()).isAfter(LocalDateTime.now());

                // 관리자도 아니고, 주인도 아니고, 세션 인증도 안됐으면 차단
                if (!isAdmin && !isOwner && !isSessionValid) {
                    throw new BusinessException(ErrorCode.OPERATION_NOT_ALLOWED, "비밀글 접근 권한이 없습니다.");
                }
            }
            
            model.addAttribute("QnaPost", post);
        } else if (isWrite && dto.getQnaOid() == null) {
            // 신규 작성 시 빈 객체 주입 (타임리프 에러 방지)
            model.addAttribute("QnaPost", new QnaDTO());
        }

        // 3. 공통 데이터 (카테고리 목록 등)
        model.addAttribute("QnaCtgryList", codeService.getCodeListByGrpCd("EDU_CATEGORY_TYPE"));
        
    }
}
