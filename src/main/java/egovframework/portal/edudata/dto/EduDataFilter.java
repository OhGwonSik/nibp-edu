package egovframework.portal.edudata.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
public class EduDataFilter {
    private String keyword;
    private String searchType;
    private String ctgry;
    
    private Integer page;
    private Integer size;
    private String sortBy = "edu_data_oid DESC";
}
