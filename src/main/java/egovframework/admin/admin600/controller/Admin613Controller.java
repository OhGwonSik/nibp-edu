package egovframework.admin.admin600.controller;

import java.util.List;
import java.util.Map;

import org.apache.poi.ss.formula.functions.T;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import egovframework.admin.admin600.domain.Admin613VO;
import egovframework.admin.admin600.service.Admin613Service;
import egovframework.common.annotation.LogParam;
import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/popup/notice")
public class Admin613Controller {
	private final Admin613Service admin613Serivce;
	private final EgovMapComponent egovMapComponent;
	
	@GetMapping("/list")
    public ResponseEntity<ApiResponse<List<Admin613VO>>> selectNoticeList(@LogParam @RequestParam Map<String, Object> params) {
	        EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
	        List<Admin613VO> testList = admin613Serivce.selectPopupNoticeList(egovMap);
	        return new ResponseEntity<>(ApiResponse.success(testList), HttpStatus.OK);
    }
	
	@PostMapping("/upsert")
    public ResponseEntity<ApiResponse<T>> upsertNotice(@LogParam @RequestBody Map<String, Object> params) {
	        EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
	        admin613Serivce.upsertPopupNotice(egovMap);

	        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);
    }
	
}
