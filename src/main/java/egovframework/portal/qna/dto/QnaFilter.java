package egovframework.portal.qna.dto;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QnaFilter {
    private String keyword;
    private String searchType;
    private String ctgry;

    private Integer page;
    private Integer size;
    private String sortBy = "qna_oid DESC";
}
