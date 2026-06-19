package egovframework.portal.faq.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@Builder
public class FaqFilter {
    private String keyword;
    private Long faqCtgryOid;
    private String ctgry;

    private Integer page;
    private Integer size;
    private String sortBy = "faq_oid DESC";
}
