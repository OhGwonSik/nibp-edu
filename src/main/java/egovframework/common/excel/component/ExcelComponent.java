package egovframework.common.excel.component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import egovframework.common.excel.domain.ExcelConfig;
import egovframework.common.excel.domain.ExcelPageConfigDTO;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.jxls.common.Context;
import org.jxls.util.JxlsHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Component
@EnableConfigurationProperties(ExcelConfig.class)
@RequiredArgsConstructor
@Slf4j
public class ExcelComponent {
	private final ExcelConfig excelConfig;
	private final ResourceLoader resourceLoader;
    @Value("${app.excel-template-path}")
    private String excelTemplatePath;
	
	private final ObjectMapper mapper = new ObjectMapper()
	        .registerModule(new JavaTimeModule())
	        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); //ObjectMapper에 JavaTimeModule 등록
	
	/**
	 * 페이지 기반 Excel 파일 생성 (공통)
	 *
	 * excel-download-config.properties 에 정의된 페이지 설정(pageId)을 기반으로
	 * JXLS 템플릿을 사용하여 동적으로 헤더/필드를 구성하고 Excel 파일을 생성한다.
	 *
	 * @param pageId
	 * @param dataList 조회 결과 데이터 목록 (List<T>)
	 * @return byte[] 생성된 Excel 파일 (다운로드용)
	 * @throws Exception Excel 처리 중 오류 발생 시
	 */
    public <T> byte[] excelExportByPage(String pageId, List<T> dataList) throws IOException {
        log.info("excelConfig=>{}",excelConfig);
        
		if(dataList.isEmpty()) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "다운로드 할 데이터가 없습니다.");
		}
		
		ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);
		
        if (pageInfo == null) {
        	throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "엑셀 설정을 찾을 수 없습니다. pageId:" + pageId);
        }
        
        List<Map<String, String>> headerConvertMap = pageInfo.getHeader().stream()
                .map(h -> Map.of(
                        "label", h.getLabel(),
                        "field", h.getField()
                ))
                .toList();
        log.info("headerMap=>{}",headerConvertMap);
        List<String> fields = headerConvertMap.stream()
                .map(h -> h.get("field"))
                .toList();
        log.info("fields=>{}",fields);
        log.info("dataList=>{}",dataList);
        
        String templatePath = "classpath:" + excelConfig.getTemplate();
        Resource template = resourceLoader.getResource(templatePath);
        if (!template.exists()) {
        	throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "템플릿 파일을 찾을 수 없습니다: " + templatePath);
        }

        List<Map<String, Object>> normalizedList = normalizeDataList(dataList);
        
        String userNmKr = SecurityUtil.getUser().getUserNmKorn();
        String reportDate = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        try (InputStream is = template.getInputStream();
        		ByteArrayOutputStream os = new ByteArrayOutputStream()) {

				Context context = new Context();
				context.putVar("reportTitle", pageInfo.getTitle());
				context.putVar("headers", headerConvertMap);
				context.putVar("fields", fields);
				context.putVar("list", normalizedList);
				context.putVar("userNmKr", userNmKr);
				context.putVar("reportDate", reportDate);

				// JXLS 최적화 실행
	            JxlsHelper jxlsHelper = JxlsHelper.getInstance();
	            // 수식 계산 프로세서 끔
	            jxlsHelper.setProcessFormulas(false); 
	            jxlsHelper.setUseFastFormulaProcessor(true);
	            
	            jxlsHelper.processTemplate(is, os, context);
				
				return os.toByteArray();
        }
    }

    	/**
	 * 특정 템플릿 기반 로딩
	 *
	 *
	 * @param pageId
	 * @param dataList 조회 결과 데이터 목록 (List<T>)
	 * @return byte[] 생성된 Excel 파일 (다운로드용)
	 * @throws Exception Excel 처리 중 오류 발생 시
	 */
    public <T> byte[] excelExportByTemplateName(String templateName, List<T> dataList) throws IOException {
		log.info("===== Excel Template Processing =====");
		log.info("Template name: {}", templateName);
		log.info("Data list size: {}", dataList.size());
		if(!dataList.isEmpty()) {
			log.info("Data list type: {}", dataList.get(0).getClass().getName());
		}

		if(dataList.isEmpty()) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "다운로드 할 데이터가 없습니다.");
		}

		String fullPath = excelTemplatePath + templateName;
        Resource template = resourceLoader.getResource(fullPath);
        if (!template.exists()) {
        	throw new BusinessException(ErrorCode.FILE_NOT_FOUND, "템플릿 파일을 찾을 수 없습니다: " + fullPath);
        }

        try (InputStream is = template.getInputStream();
            ByteArrayOutputStream os = new ByteArrayOutputStream()) {

            Context context = new Context();
            // 테스트: 원본 DTO를 직접 넘기기 (Map 변환 없이)
            context.putVar("list", normalizeDataList(dataList));

            log.info("===== JXLS Processing =====");
            log.info("List size: {}", dataList.size());
            if(!dataList.isEmpty()) {
                log.info("List item type: {}", dataList.get(0).getClass().getName());
                log.info("First item: {}", dataList.get(0));
            }
            log.info("Context vars: {}", context.toMap().keySet());

            try {
                JxlsHelper jxlsHelper = JxlsHelper.getInstance();
                jxlsHelper.setUseFastFormulaProcessor(false);
                jxlsHelper.processTemplate(is, os, context);
                log.info("JXLS processing completed successfully");
            } catch (Exception e) {
                log.error("JXLS processing failed", e);
                throw e;
            }

            log.info("===========================");

			byte[] result = os.toByteArray();

            return result;
        }
    }
    
    /**
     * DTO/VO → Map<String, Object> 변환
     * JXLS 동적 필드 접근을 위해 반드시 필요
     */
    private Map<String, Object> convertToMap(Object obj) {
        try {
            return mapper.convertValue(obj, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Excel 데이터 변환 오류", e);
        }
    }
    
    /**
     * List<T> → List<Map<String, Object>> 변환
     * T가 Map이면 그대로 두고
     * T가 DTO/VO면 convertValue로 Map으로 변환
     */
    @SuppressWarnings("unchecked")    
    private List<Map<String, Object>> normalizeDataList(List<?> list) {
        return list.stream()
                .map(item -> {
                    if (item instanceof Map<?, ?> map) {
                        // 이미 Map이면 그대로 (캐스팅만)
                        return (Map<String, Object>) map;
                    } else {
                        // DTO/VO → Map으로 변환
                        return convertToMap(item);
                    }
                })
                .toList();
    }
    
    /**
     * 출석부 엑셀 생성 (동적 교육일 헤더, 드롭다운 유효성 검사, 시트 보호 포함)
     * 
     * @param attendanceList 출석 데이터 목록
     * @return byte[] 생성된 Excel 파일
     * @throws IOException Excel 생성 중 오류 발생 시
     */
    public byte[] createAttendanceExcel(List<?> attendanceList) throws IOException {
        log.info("===== Attendance Excel Creation =====");
        log.info("Attendance list size: {}", attendanceList.size());
        
        if (attendanceList.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "다운로드 할 데이터가 없습니다.");
        }
        
        // 출력자 정보 (현재 로그인 사용자)
        String userName = SecurityUtil.getUser() != null ? 
                SecurityUtil.getUser().getUserNmKorn() : "관리자";
        
        // 데이터 정규화
        List<Map<String, Object>> dataList = normalizeDataList(attendanceList);
        
        // Workbook 생성
        Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        Sheet sheet = workbook.createSheet("출석부");
        
        // 스타일 생성
        org.apache.poi.ss.usermodel.CellStyle headerStyle = createHeaderStyle(workbook);
        org.apache.poi.ss.usermodel.CellStyle mergedHeaderStyle = createMergedHeaderStyle(workbook);
        org.apache.poi.ss.usermodel.CellStyle dataStyle = createDataStyle(workbook);
        org.apache.poi.ss.usermodel.CellStyle centerStyle = createCenterStyle(workbook);
        org.apache.poi.ss.usermodel.CellStyle dateHeaderStyle = createDateHeaderStyle(workbook);
        
        // 교육일 목록 추출 (동적)
        java.util.List<String> eduDateList = extractEduDates(dataList);
        log.info("교육일 목록: {}", eduDateList);
        
        // 제목 및 출력자/출력일자 (1~3행)
        createTitleRows(sheet, workbook, eduDateList.size(), userName);
        
        // 헤더 생성 (4~5행)
        createHeaders(sheet, headerStyle, mergedHeaderStyle, dateHeaderStyle, eduDateList);
        
        // 데이터 생성 (6행부터)
        int rowNum = createDataRows(sheet, dataStyle, centerStyle, dataList, eduDateList);
        
        // 열 너비 자동 조정
        adjustColumnWidths(sheet, eduDateList.size());
        
        // 출석 여부 유효성 검사 설정 (Y/N만 입력 가능)
        addAttendanceValidation(sheet, rowNum, eduDateList.size());
        
        // 시트 보호 (교육일 컬럼만 수정 가능)
        protectSheet(sheet, rowNum, eduDateList.size(), centerStyle);
        
        // ByteArrayOutputStream으로 변환
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            workbook.write(os);
            workbook.close();
            return os.toByteArray();
        }
    }
    
    /**
     * 헤더 스타일 생성 (연한 파랑색 - 기존 양식과 동일)
     */
    private org.apache.poi.ss.usermodel.CellStyle createHeaderStyle(Workbook workbook) {
        org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        style.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        style.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        // RGB(217, 225, 242) - 연한 파랑색
        ((org.apache.poi.xssf.usermodel.XSSFCellStyle) style).setFillForegroundColor(
            new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte)217, (byte)225, (byte)242}, null)
        );
        style.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
        return style;
    }
    
    /**
     * 병합된 헤더 스타일 생성 (교육일) - 동일한 연한 파랑색
     */
    private org.apache.poi.ss.usermodel.CellStyle createMergedHeaderStyle(Workbook workbook) {
        org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        style.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        style.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        // RGB(217, 225, 242) - 연한 파랑색
        ((org.apache.poi.xssf.usermodel.XSSFCellStyle) style).setFillForegroundColor(
            new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte)217, (byte)225, (byte)242}, null)
        );
        style.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
        return style;
    }
    
    /**
     * 날짜 헤더 스타일 생성 - 동일한 연한 파랑색
     */
    private org.apache.poi.ss.usermodel.CellStyle createDateHeaderStyle(Workbook workbook) {
        org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        style.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        style.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        style.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        // RGB(217, 225, 242) - 연한 파랑색
        ((org.apache.poi.xssf.usermodel.XSSFCellStyle) style).setFillForegroundColor(
            new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte)217, (byte)225, (byte)242}, null)
        );
        style.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
        return style;
    }
    
    /**
     * 데이터 스타일 생성
     */
    private org.apache.poi.ss.usermodel.CellStyle createDataStyle(Workbook workbook) {
        org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
        style.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.LEFT);
        style.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        style.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        return style;
    }
    
    /**
     * 중앙 정렬 스타일 생성
     */
    private org.apache.poi.ss.usermodel.CellStyle createCenterStyle(Workbook workbook) {
        org.apache.poi.ss.usermodel.CellStyle style = workbook.createCellStyle();
        style.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        style.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        style.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        style.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        return style;
    }
    
    /**
     * 교육일 목록 추출
     */
    private java.util.List<String> extractEduDates(List<Map<String, Object>> dataList) {
        if (dataList.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        // 첫 번째 데이터에서 교육일 컬럼 추출 (eduDate1, eduDate2, eduDate3, ...)
        Map<String, Object> firstRow = dataList.get(0);
        java.util.List<String> dates = new java.util.ArrayList<>();
        
        int index = 1;
        while (true) {
            String key = "eduDate" + index;
            if (firstRow.containsKey(key) && firstRow.get(key) != null) {
                dates.add(String.valueOf(firstRow.get(key)));
                index++;
            } else {
                break;
            }
        }
        
        return dates;
    }
    
    /**
     * 제목 행 생성 (출력자/출력일자 우측 상단 표시)
     */
    private void createTitleRows(Sheet sheet, Workbook workbook, int eduDateCount, String userName) {
        // 제목 스타일
        org.apache.poi.ss.usermodel.CellStyle titleStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);
        titleStyle.setFont(titleFont);
        titleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        titleStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        
        // 우측 정렬 스타일
        org.apache.poi.ss.usermodel.CellStyle rightStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font rightFont = workbook.createFont();
        rightFont.setFontHeightInPoints((short) 10);
        rightStyle.setFont(rightFont);
        rightStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.RIGHT);
        rightStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        
        // 1행: 출력자
        Row row1 = sheet.createRow(0);
        row1.setHeightInPoints(18);
        int lastCol = 4 + eduDateCount; // 번호, 구분, 회원아이디, 신청자명, 소속기관, 교육일들
        Cell userCell = row1.createCell(lastCol);
        userCell.setCellValue("출력자: " + userName);
        userCell.setCellStyle(rightStyle);
        
        // 2행: 제목 + 출력일자
        Row row2 = sheet.createRow(1);
        row2.setHeightInPoints(25);
        
        // 제목 (병합)
        Cell titleCell = row2.createCell(0);
        titleCell.setCellValue("출석부");
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(1, 1, 0, lastCol - 1));
        
        // 출력일자 (우측)
        Cell dateCell = row2.createCell(lastCol);
        String currentDate = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("출력일자: yyyy-MM-dd HH:mm:ss"));
        dateCell.setCellValue(currentDate);
        dateCell.setCellStyle(rightStyle);
        
        // 3행: 빈 행
        sheet.createRow(2);
    }
    
    /**
     * 헤더 생성 (병합된 셀에도 모든 테두리 적용)
     */
    private void createHeaders(Sheet sheet, org.apache.poi.ss.usermodel.CellStyle headerStyle,
                               org.apache.poi.ss.usermodel.CellStyle mergedHeaderStyle,
                               org.apache.poi.ss.usermodel.CellStyle dateHeaderStyle,
                               java.util.List<String> eduDateList) {
        // 4행: 병합된 헤더
        Row mergedHeaderRow = sheet.createRow(3);
        mergedHeaderRow.setHeightInPoints(20);
        
        String[] fixedHeaders = {"번호", "구분", "회원아이디", "신청자명", "소속기관"};
        int colIndex = 0;
        
        // 고정 헤더 (4~5행 병합)
        for (String header : fixedHeaders) {
            // 4행 셀
            Cell cell4 = mergedHeaderRow.createCell(colIndex);
            cell4.setCellValue(header);
            cell4.setCellStyle(headerStyle);
            
            // 5행 셀도 생성 (병합되지만 테두리를 위해)
            Row dateHeaderRow = sheet.getRow(4);
            if (dateHeaderRow == null) {
                dateHeaderRow = sheet.createRow(4);
                dateHeaderRow.setHeightInPoints(18);
            }
            Cell cell5 = dateHeaderRow.createCell(colIndex);
            cell5.setCellStyle(headerStyle);
            
            // 4~5행 병합
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(3, 4, colIndex, colIndex));
            colIndex++;
        }
        
        // 교육일 병합 헤더
        if (!eduDateList.isEmpty()) {
            // 4행 교육일 병합 헤더 - 모든 셀 생성
            for (int i = 0; i < eduDateList.size(); i++) {
                Cell eduCell = mergedHeaderRow.createCell(colIndex + i);
                if (i == 0) {
                    eduCell.setCellValue("교육일");
                }
                eduCell.setCellStyle(mergedHeaderStyle);
            }
            
            // 병합 영역 설정
            if (eduDateList.size() > 1) {
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(
                        3, 3, colIndex, colIndex + eduDateList.size() - 1));
            }
            
            // 5행: 실제 날짜
            Row dateHeaderRow = sheet.getRow(4);
            if (dateHeaderRow == null) {
                dateHeaderRow = sheet.createRow(4);
                dateHeaderRow.setHeightInPoints(18);
            }
            for (int i = 0; i < eduDateList.size(); i++) {
                Cell dateCell = dateHeaderRow.createCell(colIndex + i);
                dateCell.setCellValue(eduDateList.get(i));
                dateCell.setCellStyle(dateHeaderStyle);
            }
        }
    }
    
    /**
     * 데이터 행 생성 (모든 셀에 테두리 적용)
     */
    private int createDataRows(Sheet sheet, org.apache.poi.ss.usermodel.CellStyle dataStyle,
                               org.apache.poi.ss.usermodel.CellStyle centerStyle,
                               List<Map<String, Object>> dataList,
                               java.util.List<String> eduDateList) {
        int rowNum = 5; // 6행부터 시작
        
        for (int i = 0; i < dataList.size(); i++) {
            Map<String, Object> data = dataList.get(i);
            Row row = sheet.createRow(rowNum++);
            row.setHeightInPoints(18);
            
            int colIndex = 0;
            
            // 번호
            Cell numCell = row.createCell(colIndex++);
            numCell.setCellValue(i + 1);
            numCell.setCellStyle(centerStyle);
            
            // 구분
            Cell typeCell = row.createCell(colIndex++);
            typeCell.setCellValue(getStringValue(data, "userType"));
            typeCell.setCellStyle(centerStyle);
            
            // 회원아이디
            Cell userIdCell = row.createCell(colIndex++);
            userIdCell.setCellValue(getStringValue(data, "userId"));
            userIdCell.setCellStyle(dataStyle);
            
            // 신청자명
            Cell nameCell = row.createCell(colIndex++);
            nameCell.setCellValue(getStringValue(data, "userName"));
            nameCell.setCellStyle(dataStyle);
            
            // 소속기관
            Cell orgCell = row.createCell(colIndex++);
            orgCell.setCellValue(getStringValue(data, "orgNm"));
            orgCell.setCellStyle(dataStyle);
            
            // 교육일별 출석 여부 (빈 셀도 생성하여 테두리 적용)
            for (int j = 0; j < eduDateList.size(); j++) {
                Cell attendCell = row.createCell(colIndex++);
                String attendKey = "attend" + (j + 1);
                String attendValue = getStringValue(data, attendKey);
                attendCell.setCellValue(attendValue);
                attendCell.setCellStyle(centerStyle);
            }
        }
        
        return rowNum;
    }
    
    /**
     * 열 너비 조정 (수료처리 제거)
     */
    private void adjustColumnWidths(Sheet sheet, int eduDateCount) {
        sheet.setColumnWidth(0, 2000);  // 번호 (좁게)
        sheet.setColumnWidth(1, 3000);  // 구분
        sheet.setColumnWidth(2, 4500);  // 회원아이디
        sheet.setColumnWidth(3, 4000);  // 신청자명
        sheet.setColumnWidth(4, 6000);  // 소속기관
        
        // 교육일 컬럼들
        for (int i = 0; i < eduDateCount; i++) {
            sheet.setColumnWidth(5 + i, 4000);
        }
    }
    
    /**
     * 출석 여부 데이터 유효성 검사 (출석/결석만 입력 가능, 드롭다운 없음)
     */
    private void addAttendanceValidation(Sheet sheet, int lastRowNum, int eduDateCount) {
        org.apache.poi.ss.usermodel.DataValidationHelper validationHelper = sheet.getDataValidationHelper();
        org.apache.poi.ss.usermodel.DataValidationConstraint constraint = 
                validationHelper.createExplicitListConstraint(new String[]{"출석", "결석"});
        
        // 교육일 컬럼들에 대해 유효성 검사 설정
        for (int i = 0; i < eduDateCount; i++) {
            int colIndex = 5 + i; // 교육일 시작 컬럼
            org.apache.poi.ss.util.CellRangeAddressList addressList = 
                    new org.apache.poi.ss.util.CellRangeAddressList(5, lastRowNum - 1, colIndex, colIndex);
            org.apache.poi.ss.usermodel.DataValidation validation = 
                    validationHelper.createValidation(constraint, addressList);
            
            // 유효성 검사 설정 (드롭다운 화살표 숨김)
            validation.setEmptyCellAllowed(true); // 빈 값 허용
            validation.setShowErrorBox(true);
            validation.setSuppressDropDownArrow(true); // 드롭다운 화살표 숨김
            validation.setErrorStyle(org.apache.poi.ss.usermodel.DataValidation.ErrorStyle.STOP);
            validation.createErrorBox("입력 오류", "출석,결석만 입력 가능합니다.");
            
            sheet.addValidationData(validation);
        }
    }
    
    /**
     * 시트 보호 설정 (교육일 컬럼만 수정 가능)
     */
    private void protectSheet(Sheet sheet, int lastRowNum, int eduDateCount, 
                             org.apache.poi.ss.usermodel.CellStyle centerStyle) {
        Workbook workbook = sheet.getWorkbook();
        
        // 잠금 해제된 스타일 생성 (교육일 셀용)
        org.apache.poi.ss.usermodel.CellStyle unlockedStyle = workbook.createCellStyle();
        unlockedStyle.cloneStyleFrom(centerStyle);
        unlockedStyle.setLocked(false); // 잠금 해제
        unlockedStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        unlockedStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        unlockedStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        unlockedStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        unlockedStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        unlockedStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
        
        // 데이터 행 (6행부터)의 교육일 셀만 잠금 해제
        for (int rowIdx = 5; rowIdx < lastRowNum; rowIdx++) {
            Row row = sheet.getRow(rowIdx);
            if (row == null) continue;
            
            // 교육일 컬럼만 잠금 해제
            for (int colIdx = 5; colIdx < 5 + eduDateCount; colIdx++) {
                Cell cell = row.getCell(colIdx);
                if (cell != null) {
                    cell.setCellStyle(unlockedStyle);
                }
            }
        }
        
        // 시트 보호 활성화 (비밀번호 없음)
        sheet.protectSheet("");
    }
    
    /**
     * Map에서 String 값 가져오기
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return "";
        }
        return String.valueOf(value);
    }
    
    /**
     * 출석부 엑셀 파일 파싱
     * 
     * @param file 업로드된 엑셀 파일
     * @return List<Map<String, Object>> 파싱된 데이터
     * @throws IOException 파일 읽기 실패 시
     */
    public List<Map<String, Object>> parseAttendanceExcel(MultipartFile file) throws IOException {
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        
        try (java.io.InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            // 헤더 행 파싱 (4행: 병합된 헤더, 5행: 교육일 날짜)
            Row headerRow1 = sheet.getRow(3); // 4행 (0-based index)
            Row headerRow2 = sheet.getRow(4); // 5행
            
            if (headerRow1 == null || headerRow2 == null) {
                throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "엑셀 헤더가 올바르지 않습니다.");
            }
            
            // 교육일 컬럼 개수 파악
            int eduDateStartCol = 5; // F열부터
            java.util.List<String> eduDates = new java.util.ArrayList<>();
            
            for (int colIdx = eduDateStartCol; colIdx < headerRow2.getLastCellNum(); colIdx++) {
                Cell cell = headerRow2.getCell(colIdx);
                if (cell != null && cell.getCellType() != org.apache.poi.ss.usermodel.CellType.BLANK) {
                    String dateValue = cell.getStringCellValue();
                    if (dateValue != null && !dateValue.trim().isEmpty()) {
                        eduDates.add(dateValue.trim());
                    } else {
                        break;
                    }
                } else {
                    break;
                }
            }
            
            // 데이터 행 파싱 (6행부터)
            for (int rowIdx = 5; rowIdx <= sheet.getLastRowNum(); rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null) continue;
                
                // 첫 번째 셀(번호)이 비어있으면 skip
                Cell firstCell = row.getCell(0);
                if (firstCell == null || firstCell.getCellType() == org.apache.poi.ss.usermodel.CellType.BLANK) {
                    continue;
                }
                
                Map<String, Object> rowData = new java.util.HashMap<>();
                
                // 번호 (A열, index 0) - skip
                // 구분 (B열, index 1)
                rowData.put("userType", getCellValueAsString(row.getCell(1)));
                
                // 회원아이디 (C열, index 2)
                rowData.put("userId", getCellValueAsString(row.getCell(2)));
                
                // 신청자명 (D열, index 3)
                rowData.put("userName", getCellValueAsString(row.getCell(3)));
                
                // 소속기관 (E열, index 4)
                rowData.put("orgNm", getCellValueAsString(row.getCell(4)));
                
                // 교육일별 출석 여부 (F열부터)
                for (int i = 0; i < eduDates.size(); i++) {
                    String attendKey = "attend" + (i + 1);
                    String attendValue = getCellValueAsString(row.getCell(eduDateStartCol + i));
                    rowData.put(attendKey, attendValue);
                    rowData.put("eduDate" + (i + 1), eduDates.get(i));
                }
                
                result.add(rowData);
            }
        }
        return result;
    }
    
    /**
     * 셀 값을 String으로 변환
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * Admin701 교육생 유형별 통계 엑셀 생성 (동적 컬럼)
     *
     * @param eduTrgtCd 교육대상 코드 (GEN/EMB/BIO/ETC)
     * @param dataList 통계 데이터 목록
     * @return byte[] 생성된 Excel 파일
     * @throws IOException Excel 생성 중 오류 발생 시
     */
    public byte[] createAdmin701Excel(String eduTrgtCd, List<?> dataList) throws IOException {
        log.info("===== Admin701 Excel Creation =====");
        log.info("eduTrgtCd: {}, Data list size: {}", eduTrgtCd, dataList.size());

        if (dataList.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "다운로드 할 데이터가 없습니다.");
        }

        // 데이터 정규화
        List<Map<String, Object>> normalizedList = normalizeDataList(dataList);

        // Workbook 생성
        Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        Sheet sheet = workbook.createSheet("교육생 유형별 통계");

        // 스타일 생성
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        CellStyle centerStyle = createCenterStyle(workbook);

        // 컬럼 정의 로드
        ColumnDefinition colDef = getColumnDefinition(eduTrgtCd);

        // 헤더 생성
        createAdmin701Headers(sheet, headerStyle, colDef);

        // 데이터 생성
        createAdmin701DataRows(sheet, dataStyle, centerStyle, normalizedList, colDef);

        // 열 너비 자동 조정
        adjustAdmin701ColumnWidths(sheet, colDef);

        // ByteArrayOutputStream으로 변환
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            workbook.write(os);
            workbook.close();
            return os.toByteArray();
        }
    }

    /**
     * 컬럼 정의 클래스
     */
    private static class ColumnDefinition {
        List<String> commonHeaders = new java.util.ArrayList<>();
        List<CategoryColumn> categoryColumns = new java.util.ArrayList<>();
        List<String> summaryHeaders = new java.util.ArrayList<>();

        static class CategoryColumn {
            String header;
            List<SubColumn> subColumns = new java.util.ArrayList<>();
        }

        static class SubColumn {
            String header;
            String field;
        }
    }

    /**
     * 교육대상별 컬럼 정의 가져오기
     */
    private ColumnDefinition getColumnDefinition(String eduTrgtCd) {
        ColumnDefinition def = new ColumnDefinition();

        // 공통 컬럼
        def.commonHeaders.add("번호");
        def.commonHeaders.add("교육번호");
        def.commonHeaders.add("교육대상");
        def.commonHeaders.add("교육명");

        // 카테고리별 세부 컬럼
        if ("GEN".equals(eduTrgtCd)) {
            addCategoryColumn(def, "총괄책임자", "gen001Complete", "gen001Incomplete");
            addCategoryColumn(def, "검사담당자", "gen002Complete", "gen002Incomplete");
            addCategoryColumn(def, "결과분석·전달 담당자", "gen003Complete", "gen003Incomplete");
            addCategoryColumn(def, "결과정보처리 담당자", "gen004Complete", "gen004Incomplete");
            addCategoryColumn(def, "검사서비스관리 담당자", "gen005Complete", "gen005Incomplete");
            addCategoryColumn(def, "기타", "gen100Complete", "gen100Incomplete");
        } else if ("EMB".equals(eduTrgtCd)) {
            addCategoryColumn(def, "의료인력", "emb001Complete", "emb001Incomplete");
            addCategoryColumn(def, "간호인력", "emb002Complete", "emb002Incomplete");
            addCategoryColumn(def, "배아생성 담당인력", "emb003Complete", "emb003Incomplete");
            addCategoryColumn(def, "기타", "emb100Complete", "emb100Incomplete");
        } else if ("BIO".equals(eduTrgtCd)) {
            addCategoryColumn(def, "정보의 관리 및 보안을 담당하는 책임자", "bio001Complete", "bio001Incomplete");
            addCategoryColumn(def, "인체유래물등의 연구를 위한 연구자", "bio002Complete", "bio002Incomplete");
            addCategoryColumn(def, "기타", "bio100Complete", "bio100Incomplete");
        }
        // ETC는 세부 컬럼 없음

        // 합계 컬럼
        def.summaryHeaders.add("전체 신청");
        def.summaryHeaders.add("전체 수료");

        return def;
    }

    /**
     * 카테고리 컬럼 추가 헬퍼
     */
    private void addCategoryColumn(ColumnDefinition def, String header, String completeField, String incompleteField) {
        ColumnDefinition.CategoryColumn col = new ColumnDefinition.CategoryColumn();
        col.header = header;

        ColumnDefinition.SubColumn subComplete = new ColumnDefinition.SubColumn();
        subComplete.header = "수료";
        subComplete.field = completeField;
        col.subColumns.add(subComplete);

        ColumnDefinition.SubColumn subIncomplete = new ColumnDefinition.SubColumn();
        subIncomplete.header = "미수료";
        subIncomplete.field = incompleteField;
        col.subColumns.add(subIncomplete);

        def.categoryColumns.add(col);
    }

    /**
     * Admin701 헤더 생성
     */
    private void createAdmin701Headers(Sheet sheet, CellStyle headerStyle, ColumnDefinition colDef) {
        if (colDef.categoryColumns.isEmpty()) {
            // ETC: 단일 행 헤더
            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(20);

            int colIndex = 0;
            for (String header : colDef.commonHeaders) {
                Cell cell = headerRow.createCell(colIndex++);
                cell.setCellValue(header);
                cell.setCellStyle(headerStyle);
            }
            for (String header : colDef.summaryHeaders) {
                Cell cell = headerRow.createCell(colIndex++);
                cell.setCellValue(header);
                cell.setCellStyle(headerStyle);
            }
        } else {
            // GEN/EMB/BIO: 2행 헤더
            Row row1 = sheet.createRow(0);
            Row row2 = sheet.createRow(1);
            row1.setHeightInPoints(20);
            row2.setHeightInPoints(20);

            int colIndex = 0;

            // 공통 컬럼 (rowspan=2)
            for (String header : colDef.commonHeaders) {
                Cell cell1 = row1.createCell(colIndex);
                cell1.setCellValue(header);
                cell1.setCellStyle(headerStyle);

                Cell cell2 = row2.createCell(colIndex);
                cell2.setCellStyle(headerStyle);

                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 1, colIndex, colIndex));
                colIndex++;
            }

            // 카테고리 컬럼 (colspan)
            for (ColumnDefinition.CategoryColumn catCol : colDef.categoryColumns) {
                int startCol = colIndex;

                // 1행: 카테고리 헤더 (colspan)
                for (int i = 0; i < catCol.subColumns.size(); i++) {
                    Cell cell = row1.createCell(colIndex + i);
                    if (i == 0) {
                        cell.setCellValue(catCol.header);
                    }
                    cell.setCellStyle(headerStyle);
                }

                if (catCol.subColumns.size() > 1) {
                    sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(
                        0, 0, startCol, startCol + catCol.subColumns.size() - 1));
                }

                // 2행: 수료/미수료
                for (ColumnDefinition.SubColumn subCol : catCol.subColumns) {
                    Cell cell = row2.createCell(colIndex++);
                    cell.setCellValue(subCol.header);
                    cell.setCellStyle(headerStyle);
                }
            }

            // 합계 컬럼 (rowspan=2)
            for (String header : colDef.summaryHeaders) {
                Cell cell1 = row1.createCell(colIndex);
                cell1.setCellValue(header);
                cell1.setCellStyle(headerStyle);

                Cell cell2 = row2.createCell(colIndex);
                cell2.setCellStyle(headerStyle);

                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 1, colIndex, colIndex));
                colIndex++;
            }
        }
    }

    /**
     * Admin701 데이터 행 생성
     */
    private void createAdmin701DataRows(Sheet sheet, CellStyle dataStyle, CellStyle centerStyle,
                                        List<Map<String, Object>> dataList, ColumnDefinition colDef) {
        int rowNum = colDef.categoryColumns.isEmpty() ? 1 : 2; // ETC는 1행부터, 나머지는 2행부터

        for (int i = 0; i < dataList.size(); i++) {
            Map<String, Object> data = dataList.get(i);
            Row row = sheet.createRow(rowNum++);
            row.setHeightInPoints(18);

            int colIndex = 0;

            // 번호
            Cell numCell = row.createCell(colIndex++);
            numCell.setCellValue(i + 1);
            numCell.setCellStyle(centerStyle);

            // 교육번호
            Cell courseNoCell = row.createCell(colIndex++);
            courseNoCell.setCellValue(getLongValue(data, "crclmOid"));
            courseNoCell.setCellStyle(centerStyle);

            // 교육대상
            Cell eduTargetCell = row.createCell(colIndex++);
            eduTargetCell.setCellValue(getEduTargetCdName(getStringValue(data, "eduTrgtCd")));
            eduTargetCell.setCellStyle(centerStyle);

            // 교육명
            Cell courseNmCell = row.createCell(colIndex++);
            courseNmCell.setCellValue(getStringValue(data, "crclmNm"));
            courseNmCell.setCellStyle(dataStyle);

            // 카테고리별 세부 데이터
            for (ColumnDefinition.CategoryColumn catCol : colDef.categoryColumns) {
                for (ColumnDefinition.SubColumn subCol : catCol.subColumns) {
                    Cell cell = row.createCell(colIndex++);
                    cell.setCellValue(getLongValue(data, subCol.field));
                    cell.setCellStyle(centerStyle);
                }
            }

            // 합계
            Cell totalApplyCell = row.createCell(colIndex++);
            totalApplyCell.setCellValue(getLongValue(data, "totalApply"));
            totalApplyCell.setCellStyle(centerStyle);

            Cell totalCompleteCell = row.createCell(colIndex++);
            totalCompleteCell.setCellValue(getLongValue(data, "totalComplete"));
            totalCompleteCell.setCellStyle(centerStyle);
        }
    }

    /**
     * Admin701 열 너비 조정
     */
    private void adjustAdmin701ColumnWidths(Sheet sheet, ColumnDefinition colDef) {
        sheet.setColumnWidth(0, 2000);   // 번호
        sheet.setColumnWidth(1, 3000);   // 교육번호
        sheet.setColumnWidth(2, 5000);   // 교육대상
        sheet.setColumnWidth(3, 15000);  // 교육명 (넓게)

        int colIndex = 4;

        // 카테고리 컬럼
        for (ColumnDefinition.CategoryColumn catCol : colDef.categoryColumns) {
            for (int i = 0; i < catCol.subColumns.size(); i++) {
                sheet.setColumnWidth(colIndex++, 3000);
            }
        }

        // 합계 컬럼
        sheet.setColumnWidth(colIndex++, 3000);
        sheet.setColumnWidth(colIndex++, 3000);
    }

    /**
     * 교육대상 코드명 변환
     */
    private String getEduTargetCdName(String code) {
        if (code == null) return "";
        switch (code) {
            case "GEN": return "유전자검사기관";
            case "EMB": return "배아생성의료기관";
            case "BIO": return "인체유래물은행";
            case "ETC": return "기타";
            default: return "";
        }
    }

    /**
     * Long 값 가져오기
     */
    private long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return 0L;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
