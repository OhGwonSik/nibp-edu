package egovframework.common.search.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import egovframework.common.search.component.NgramQueryComponent;
import egovframework.common.search.service.IntegratedSearchService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/common/search")
public class IntegratedSearchController {
    private final IntegratedSearchService integratedSearchService;
    private final NgramQueryComponent ngramQueryComponent;
    
    // 2글자 이상으로 조건 
    //public ResponseEntity<Map<String, Object>> searchIntegrated(@ModelAttribute IntegratedSearchRequest request) {

        // 리스트 조회 후 data리스트에 삽입
        
    //}
}
