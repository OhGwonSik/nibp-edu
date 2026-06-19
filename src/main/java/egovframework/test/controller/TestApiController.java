package egovframework.test.controller;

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

import egovframework.common.component.EgovMapComponent;
import egovframework.common.dto.ApiResponse;
import egovframework.test.domain.TestVO;
import egovframework.test.service.TestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j // log
@RestController // json api
@RequiredArgsConstructor
@RequestMapping("/api/test")
public class TestApiController {
	private final TestService testService;
	private final EgovMapComponent egovMapComponent;
	
	// 나중에 스웨거 추가할 수 도 있음.
	@GetMapping("/selectTestList") // 간단한 조회
    public ResponseEntity<ApiResponse<List<TestVO>>> selectTestList(@RequestParam Map<String, Object> params) { // DTO로 받을 시 @ModelAttribute 및 해당 객체에 bean validation 적용할 것. 
		
		try {
	        EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
	        List<TestVO> testList = testService.selectTestList(egovMap); // 상황에 따라 map 등 다른 형식 사용 가능
	        return new ResponseEntity<>(ApiResponse.success(testList), HttpStatus.OK);
		} catch(Exception e) {
			return new ResponseEntity<>(ApiResponse.error(HttpStatus.BAD_REQUEST,"조회 오류 발생"), HttpStatus.BAD_REQUEST);
		}
    }
	
	@PostMapping("/upsertTestList") // 복잡한 조회 및 비즈니스 로직용(upsert). 비즈니스 로직은 반드시 서비스에서 처리
    public ResponseEntity<ApiResponse<T>> upsertTestList(@RequestBody Map<String, Object> params) {// DTO로 받을 시 @Valid @RequestBody + BindingResult bean validation 적용
		
		try {
	        EgovMap egovMap = egovMapComponent.convertToEgovMap(params);
	        testService.upsertTest(egovMap); // 로직에 맞는 함수 호출

	        return new ResponseEntity<>(ApiResponse.success(), HttpStatus.OK);
			
		} catch(Exception e) {			
	        return new ResponseEntity<>(ApiResponse.error(HttpStatus.BAD_REQUEST,"작업 오류 발생"), HttpStatus.BAD_REQUEST);
		}
    }
}
