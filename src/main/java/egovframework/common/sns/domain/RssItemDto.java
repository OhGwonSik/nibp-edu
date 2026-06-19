package egovframework.common.sns.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RssItemDto {
    private String title;
    private String link;
    private String description;
    private String publishedDate;
}
