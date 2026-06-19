package egovframework.admin.admin700.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Admin704SearchDTO {
    private String ednstBgngDt; 
    private String ednstEndDt; 
    private String eduTrgtCd;
    private int page;
    private int size;
    private String pageId;
    private String reason;
}
