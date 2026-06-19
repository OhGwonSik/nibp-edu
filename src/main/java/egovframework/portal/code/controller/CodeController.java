package egovframework.portal.code.controller;

import egovframework.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import egovframework.portal.code.domain.CodeResponseDTO;
import egovframework.portal.code.service.CodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/common/code")
public class CodeController {
    private final CodeService codeService;

    /**
     * group_code_no로 공통 코드 조회 (페이징 없음)
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<CodeResponseDTO>>> getCodeList(@RequestParam("grpCdOid") Integer grpCdOid) {
        List<CodeResponseDTO> codes = codeService.getCodeList(grpCdOid);
        return ResponseEntity.ok(ApiResponse.success(codes));
    }

    /**
     * group_cd로 공통 코드 조회 (페이징 없음)
     */
    @GetMapping("/grpCd/list")
    public ResponseEntity<ApiResponse<List<CodeResponseDTO>>> getCodeListByGrpCd(@RequestParam("grpCd") String grpCd) {
        List<CodeResponseDTO> codes = codeService.getCodeListByGrpCd(grpCd);
        return ResponseEntity.ok(ApiResponse.success(codes));
    }

    @GetMapping("/boardType/list")
    public ResponseEntity<ApiResponse<List<CodeResponseDTO>>> selectBoardTypeList() {
        List<CodeResponseDTO> codes = codeService.selectBoardTypeList();
        return ResponseEntity.ok(ApiResponse.success(codes));
    }
}
