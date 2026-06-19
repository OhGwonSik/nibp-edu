package egovframework.portal.user.controller;

import egovframework.common.auth.domain.BaseUser;
import egovframework.common.dto.ApiResponse;
import egovframework.common.exception.BusinessException;
import egovframework.common.util.CookieUtil;
import egovframework.portal.user.dto.UserDTO;
import egovframework.portal.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@Controller
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;
    private final CookieUtil cookieUtil;

    /** 약관 동의 값 세션에 저장 후 정보입력 페이지로 이동 */
    @PostMapping("/signup/terms")
    public String handleTermsAgree(
            @RequestParam("term_agree_yn")       String trmsAgreYn,
            @RequestParam("ps_info_agree_yn")    String prvcPvsnAgreYn,
            @RequestParam("ps_info_prv_3pt_yn")  String psInfoPrv3ptYn,
            @RequestParam("ps_info_ent_proc_yn") String cnsgnPvsnAgreYn,
            HttpSession session
    ) {
        // 조작 대비해서 서버에서 한 번 더 검증
        if (!"Y".equals(trmsAgreYn)
                || !"Y".equals(prvcPvsnAgreYn)
                || !"Y".equals(psInfoPrv3ptYn)
                || !"Y".equals(cnsgnPvsnAgreYn)) {
            // 하나라도 동의 안 했으면 다시 약관 페이지로
            return "redirect:/signup/terms?error=required";
        }

        session.setAttribute("term_agree_yn",       trmsAgreYn);
        session.setAttribute("ps_info_agree_yn",    prvcPvsnAgreYn);
        session.setAttribute("ps_info_prv_3pt_yn",  psInfoPrv3ptYn);
        session.setAttribute("ps_info_ent_proc_yn", cnsgnPvsnAgreYn);

        // 다음 단계(정보입력 화면)으로
        return "redirect:/signup/form";
    }

    /** 정보입력 화면 진입 전에 세션 검증 */
    @GetMapping("/signup/form")
    public String showSignupForm(HttpSession session,
                                 @AuthenticationPrincipal BaseUser principal) {

        if (principal != null) {
            return "redirect:/main";
        }

        String trmsAgreYn     = (String) session.getAttribute("term_agree_yn");
        String prvcPvsnAgreYn   = (String) session.getAttribute("ps_info_agree_yn");
        String psInfoPrv3ptYn  = (String) session.getAttribute("ps_info_prv_3pt_yn");
        String cnsgnPvsnAgreYn = (String) session.getAttribute("ps_info_ent_proc_yn");

        if (!"Y".equals(trmsAgreYn)
                || !"Y".equals(prvcPvsnAgreYn)
                || !"Y".equals(psInfoPrv3ptYn)
                || !"Y".equals(cnsgnPvsnAgreYn)) {
            return "redirect:/signup/terms?error=required";
        }

        return "portal/signup/form";
    }

    /** 실제 회원 가입 저장 */
    @PostMapping("/signup/save")
    public String signupJoin(
            UserDTO dto,
            @RequestParam(value = "certificateFile", required = false) MultipartFile certificateFile,
            HttpSession session
    ) {
        // 세션에서 약관 동의값 재확인 + DTO에 반영
        String trmsAgreYn     = (String) session.getAttribute("term_agree_yn");
        String prvcPvsnAgreYn   = (String) session.getAttribute("ps_info_agree_yn");
        String psInfoPrv3ptYn  = (String) session.getAttribute("ps_info_prv_3pt_yn");
        String cnsgnPvsnAgreYn = (String) session.getAttribute("ps_info_ent_proc_yn");

        if (!"Y".equals(trmsAgreYn)
                || !"Y".equals(prvcPvsnAgreYn)
                || !"Y".equals(psInfoPrv3ptYn)
                || !"Y".equals(cnsgnPvsnAgreYn)) {
            return "redirect:/signup/terms?error=required";
        }

        Boolean signupPhoneVerified = (Boolean) session.getAttribute("signup_phone_verified");
        if (signupPhoneVerified == null || !signupPhoneVerified) {
            // 본인인증 하지 않은 경우
            return "redirect:/signup/info?error=phone";
        }

        dto.setTrmsAgreYn(trmsAgreYn);
        dto.setPrvcPvsnAgreYn(prvcPvsnAgreYn);
        dto.setPsInfoPrv3ptYn(psInfoPrv3ptYn);
        dto.setCnsgnPvsnAgreYn(cnsgnPvsnAgreYn);

        try {
            userService.signup(dto, certificateFile);
        } catch (BusinessException e) {
            log.warn("회원가입 검증 실패: {}", e.getMessage());
            String msg = e.getDetails() != null ? e.getDetails() : e.getMessage();
            return "redirect:/signup/form?error=" + URLEncoder.encode(msg, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("회원가입 처리 중 오류 발생", e);
            return "redirect:/signup/form?error=" + URLEncoder.encode("회원가입 처리 중 오류가 발생했습니다. 다시 시도해 주세요.", StandardCharsets.UTF_8);
        }

        // 약관 세션은 가입 후 제거
        session.removeAttribute("term_agree_yn");
        session.removeAttribute("ps_info_agree_yn");
        session.removeAttribute("ps_info_prv_3pt_yn");
        session.removeAttribute("ps_info_ent_proc_yn");

        return "redirect:/signup/complete";
    }

    /**
     * 아이디 중복확인
     */
    @GetMapping("/api/common/portal/user/checkId")
    public ResponseEntity<ApiResponse<Boolean>> checkUserId(@RequestParam String userId) {
        boolean available = userService.isUserIdAvailable(userId);
        return ResponseEntity.ok(ApiResponse.success(available));
    }

    /**
     * 이메일 중복체크
     */
    @PostMapping("/api/common/portal/user/checkEmail")
    public ResponseEntity<ApiResponse<Boolean>> checkUserEmail(@Valid @RequestBody UserDTO userDTO) {
        boolean available = userService.isEmailAvailable(userDTO);
        return ResponseEntity.ok(ApiResponse.success(available));
    }

    /**
     * 휴대폰 중복체크
     */
    @PostMapping("/api/common/portal/user/checkPhone")
    public ResponseEntity<ApiResponse<Boolean>> checkUserPhone(@Valid @RequestBody UserDTO userDTO) {
        boolean available = userService.isPhoneAvailable(userDTO);
        return ResponseEntity.ok(ApiResponse.success(available));
    }

    /**
     * 마이페이지 > 회원정보수정 화면
     */
    @GetMapping("/page/mypage01")
    public String mypageForm(HttpSession session,
                             Model model,
                             @AuthenticationPrincipal BaseUser principal ) {
        if (principal == null) {
            return "redirect:/login";
        }

        // UserCertificateDto cert = null;
        BaseUser userInfo = userService.selectUserByUserOidDecrypted(principal.getUserOid());
        // cert = userService.selectCertificateByUserOid(principal.getUserOid());

        model.addAttribute("user", userInfo);
        // model.addAttribute("certificate", cert);
        return "portal/page/mypage01";
    }

    /**
     * 회원정보 수정 저장
     */
    @PostMapping("/api/user/portal/mypage/update")
    public String updateMypage(UserDTO dto,
                               @RequestParam(value = "certificateFile", required = false) MultipartFile certificateFile,
                               @AuthenticationPrincipal BaseUser principal ) {
        if (principal == null || principal.getUserOid() == null) {
            return "redirect:/login?reason=sessionExpired";
        }

        try {
            userService.upsertUser(dto, certificateFile);
            return "redirect:/page/mypage01?result=success";
        } catch (BusinessException e) {
            log.warn("회원정보 수정 검증 실패: {}", e.getMessage());
            String msg = e.getDetails() != null ? e.getDetails() : e.getMessage();
            return "redirect:/page/mypage01?result=" + URLEncoder.encode(msg, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("회원정보 수정 중 오류 발생", e);
            return "redirect:/page/mypage01?result=" + URLEncoder.encode("회원정보 수정 중 오류가 발생했습니다.", StandardCharsets.UTF_8);
        }
    }

    /**
     * 비밀번호 변경
     */
    @PostMapping("/api/user/portal/mypage/updatePswd")
    public ResponseEntity<ApiResponse<Integer>> updatePswd(@Valid @RequestBody UserDTO dto,
                                                                 @AuthenticationPrincipal BaseUser principal) {
        try {
            Integer result = userService.updatePswd(dto, principal);
            return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Update current user password error", e);
            // return new ResponseEntity<>(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
            throw e;
        }
    }

    /**
     * 회원 탈퇴
     */
    @PostMapping("/api/user/portal/mypage/withdraw")
    public ResponseEntity<ApiResponse<Integer>> withdrawUser(@Valid @RequestBody UserDTO dto,
                                                          @AuthenticationPrincipal BaseUser principal,
                                                          HttpServletRequest request,
                                                          HttpServletResponse response) {
        try {
            Integer result = userService.withdrawUser(dto, principal);
            if (result != null && result > 0) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                SecurityContext context = SecurityContextHolder.getContext();
                context.setAuthentication(null);
                SecurityContextHolder.clearContext();
                cookieUtil.deleteAuthCookies(response);

                response.addHeader("Set-Cookie",
                        cookieUtil.deleteCookie(CookieUtil.ANONYMOUS_LOGIN_SESSION_ID_COOKIE_NAME, "/", false, true)
                );
                response.addHeader("Set-Cookie",
                        cookieUtil.deleteCookie("JSESSIONID", "/", false, true)
                );
            }
            return new ResponseEntity<>(ApiResponse.success(result), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Update current user password error", e);
            // return new ResponseEntity<>(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
            throw e;
        }
    }

    @PostMapping("/api/user/portal/mypage/certificate/delete")
    public ResponseEntity<ApiResponse<Void>> deleteMyCertificate(
            @AuthenticationPrincipal BaseUser principal) {

        if (principal == null) {
            return new ResponseEntity<>(
                    ApiResponse.error(HttpStatus.UNAUTHORIZED, "로그인 후 이용해 주세요."),
                    HttpStatus.UNAUTHORIZED
            );
        }
        userService.deleteUserCertificate(principal.getUserOid(), principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}