package egovframework.common.jasper.service;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

public interface JasperService {
    public HttpHeaders httpHeaders();
    public ResponseEntity<byte[]> getJasperResonse(List<JasperPrint> jasperPrints) throws JRException;
    public JasperReport getJasperReport(String fileName);
}