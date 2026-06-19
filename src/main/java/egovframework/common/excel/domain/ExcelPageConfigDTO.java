package egovframework.common.excel.domain;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ExcelPageConfigDTO {

	private String title;
	
	private List<ExcelColumnDTO> header;
}
