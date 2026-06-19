package egovframework.common.jasper.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.jasper.config.JasperConfig;
import egovframework.common.jasper.service.JasperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;

@Service
@RequiredArgsConstructor
@Slf4j
public class JasperServiceImpl extends EgovAbstractServiceImpl implements JasperService {

    private final JasperConfig jasperConfig;

    @Bean
    public HttpHeaders httpHeaders() {
        HttpHeaders httpHeader = new HttpHeaders();
        for (int i = 0; i < jasperConfig.getHeaderNames().size(); i++) {
            httpHeader.add(jasperConfig.getHeaderNames().get(i), jasperConfig.getHeaderValues().get(i));
        }
        log.info("{}", jasperConfig.getHeaderValues());
        return httpHeader;
    }

    public ResponseEntity<byte[]> getJasperResonse(List<JasperPrint> jasperPrints) throws JRException {
        JRPdfExporter exporter = new JRPdfExporter();
        ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
        exporter.setExporterInput(SimpleExporterInput.getInstance(jasperPrints));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(pdfOutputStream));
        exporter.exportReport();
        return getJasperResonse(pdfOutputStream);
    }

    private ResponseEntity<byte[]> getJasperResonse(ByteArrayOutputStream pdfOutputStream) {
        HttpHeaders httpHeader = httpHeaders();
        return ResponseEntity.ok().headers(httpHeader).contentType(MediaType.APPLICATION_PDF).body(pdfOutputStream.toByteArray());
    }

    /**  
     * JRXML 컴파일 제거 → .jasper만 로딩하는 최종 버전  
     */
    public JasperReport getJasperReport(String fileName) {
        try {
            String jasperFile = fileName + jasperConfig.getExtName(); // ".jasper"
            InputStream is;

            // 운영 / Docker 환경: 외부 경로
            String jasperPath = System.getenv("JASPER_PATH");
            if (jasperPath != null && !jasperPath.isEmpty()) {
                String filePath = jasperPath + "/report/" + jasperFile;
                log.debug("Loading .jasper from external path: {}", filePath);
                return (JasperReport) JRLoader.loadObject(new File(filePath));
            }

            // 로컬 개발 환경: 클래스패스
            String classPath = "/jasper/report/" + jasperFile;
            log.debug("Loading .jasper from classpath: {}", classPath);

            is = this.getClass().getResourceAsStream(classPath);
            if (is == null) {
                throw new BusinessException(ErrorCode.FILE_DOWNLOAD_FAILED, "Jasper 파일을 찾을 수 없습니다: " + jasperFile);
            }

            return (JasperReport) JRLoader.loadObject(is);

        } catch (Exception e) {
            log.error("Jasper 파일 로드 실패: {}", fileName, e);
            throw new BusinessException(ErrorCode.FILE_DOWNLOAD_FAILED, "리포트 생성 실패");
        }
    }
}
