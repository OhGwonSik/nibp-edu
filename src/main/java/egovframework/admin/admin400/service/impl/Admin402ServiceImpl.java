package egovframework.admin.admin400.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin400.domain.Admin402DTO;
import egovframework.admin.admin400.domain.Admin402EmailDTO;
import egovframework.admin.admin400.domain.Admin402KdcaExcelDTO;
import egovframework.admin.admin400.domain.Admin402ReportDTO;
import egovframework.admin.admin400.mapper.Admin402Mapper;
import egovframework.admin.admin400.service.Admin402Service;
import egovframework.common.component.AESComponent;
import egovframework.common.excel.component.ExcelComponent;
import egovframework.common.excel.domain.ExcelConfig;
import egovframework.common.excel.domain.ExcelExportResult;
import egovframework.common.excel.domain.ExcelPageConfigDTO;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.jasper.service.JasperService;
import egovframework.common.util.MaskingUtil;
import egovframework.common.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin402ServiceImpl extends EgovAbstractServiceImpl implements Admin402Service {
	private final Admin402Mapper admin402Mapper;
	private final JasperService jasperService;
	private final ExcelComponent excelComponent;
	private final ExcelConfig excelConfig;
	private final MaskingUtil maskingUtil;
	private final AESComponent aesComponent;
	
	@Override
	public PageInfo<Admin402DTO> selectAdmin402List(EgovMap egovMap) {
		int page = Integer.parseInt(String.valueOf(egovMap.get("page") == null ? 1 : egovMap.get("page")));
		int size = Integer.parseInt(String.valueOf(egovMap.get("size") == null ? 10 : egovMap.get("size")));

		PageHelper.startPage(page, size);
		
		// 겸직여부 칼럼 확인필요
		List<Admin402DTO> list = admin402Mapper.selectAdmin402List(egovMap, aesComponent.getSecretKey());

		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin402DTO> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(list);
			return new PageInfo<>(maskedList);
		}
		return new PageInfo<>(list);
	}

	@Override
	public ResponseEntity<byte[]> selectAdmin402Report(EgovMap egovMap) throws JRException {
		Admin402ReportDTO reportData = admin402Mapper.selectAdmin402Report(egovMap);

		if(reportData == null) {
			throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "수료증 정보를 찾을 수 없습니다.");
		}

		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			reportData = maskingUtil.mask(reportData);
		}

		JasperReport jasperReport = jasperService.getJasperReport((String) egovMap.get("type"));
		JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(Arrays.asList(reportData));
		Map<String, Object> parameters = new HashMap<>();
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
		return jasperService.getJasperResonse(Arrays.asList(jasperPrint));
	}

	@Override
	public ExcelExportResult admin402ExportExcel(EgovMap cond) throws IOException {
		List<Admin402DTO> admin402List = admin402Mapper.selectAdmin402List(cond, aesComponent.getSecretKey());
		if(admin402List == null || admin402List.isEmpty()) {
			throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
		}

		String pageId = (String) cond.get("pageId");
		byte[] bytes = null;
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin402DTO> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(admin402List);
			bytes = excelComponent.excelExportByPage(pageId, maskedList);
		} else {
			bytes = excelComponent.excelExportByPage(pageId, admin402List);
		}
		
		ExcelPageConfigDTO pageInfo = excelConfig.getPages().get(pageId);
		String title = pageInfo.getTitle();
	    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
	    String fileName = title + "_" + date + ".xlsx";
	    
		return new ExcelExportResult(fileName, bytes);
	}

	@Override
	public ExcelExportResult admin402ExportKdcaExcel(EgovMap cond) throws IOException {
		final String templateName = "kdca_submit_template.xlsx"; // 고정
		List<Admin402KdcaExcelDTO> admin402KdcaExcelList = admin402Mapper.selectAdmin402CourseDataListForKdca(cond, aesComponent.getSecretKey());
		if(admin402KdcaExcelList == null || admin402KdcaExcelList.isEmpty()) {
			throw new BusinessException(ErrorCode.EXCEL_DOWNLOAD_NO_DATA, "엑셀 데이터가 존재하지 않습니다.");
		}

		byte[] bytes = null;
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin402KdcaExcelDTO> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(admin402KdcaExcelList);
			bytes = excelComponent.excelExportByTemplateName(templateName, maskedList);
		} else {
			bytes = excelComponent.excelExportByTemplateName(templateName, admin402KdcaExcelList);
		}
		
		String title = "이수증 발급대장";
	    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
	    String fileName = title + "_" + date + ".xlsx";
	    
		return new ExcelExportResult(fileName, bytes);
	}

	@Override
	public boolean uploadAttendanceToExcel(EgovMap param) {
		return true;
	}

    @Override
    public List<Admin402EmailDTO> selectUserListForAlarm(List<Long> applyNos) {
        if (applyNos == null || applyNos.isEmpty()) {
            return new ArrayList<>();
        }

        List<Admin402EmailDTO> result = admin402Mapper.selectUserListForAlarm(applyNos, aesComponent.getSecretKey());

        if (SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
            return maskingUtil.maskList(result);
        }
        return result;
    }
}
