package egovframework.portal.org.controller;

import com.github.pagehelper.PageInfo;
import egovframework.common.constant.Constants;
import egovframework.common.dto.ApiResponse;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.portal.org.domain.OrgDTO;
import egovframework.portal.org.service.OrgService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/common/portal/org")
@RequiredArgsConstructor
public class OrgController {

    private final OrgService orgService;

    /**
     * 포털 회원가입 - 소속기관 검색
     */
    @GetMapping("/search")
    public ResponseEntity<PageInfo<OrgDTO>> searchOrg(@ModelAttribute OrgDTO filter) throws Exception {
        log.info("Portal org search filter={}", filter);

        PageInfo<OrgDTO> pageInfo = orgService.selectOrgList(filter);
        return ResponseEntity.ok(pageInfo);
    }

    /**
     * 기관 등록
     */
    @PutMapping("/insert")
    public ResponseEntity<ApiResponse<OrgDTO>> insertOrg(@RequestBody @Valid OrgDTO orgDTO) {
        orgDTO.setRegId(Constants.SYSTEM_ID);
        orgDTO.setMdfcnId(Constants.SYSTEM_ID);
        orgService.insertOrg(orgDTO);

        return ResponseEntity.ok(ApiResponse.success(orgDTO));
    }
    
    /*
    * 사업자 등록번호 중복 확인
    */
    @GetMapping("/checkBrno")
    public ResponseEntity<ApiResponse<Boolean>> checkBrno(
            @RequestParam("brno") String brno
    ) {
        String digits = brno.replaceAll("[^0-9]", "");

        if (digits.length() != 10) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST_FORMAT,
                    "사업자등록번호는 숫자 10자리여야 합니다."
            );
        }

        boolean available = orgService.isBizRegNoAvailable(digits);
        return ResponseEntity.ok(ApiResponse.success(available));
    }
}
