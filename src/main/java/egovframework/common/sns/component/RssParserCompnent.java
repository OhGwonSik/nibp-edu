package egovframework.common.sns.component;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;

import egovframework.common.sns.domain.RssItemDto;
import lombok.extern.slf4j.Slf4j;

// 미사용
@Slf4j
@Component
public class RssParserCompnent {
/**
     * 외부 RSS URL에 접속하여 피드를 파싱하고 DTO 리스트로 반환합니다.
     * * @param rssUrl 파싱할 RSS 피드의 URL
     * @return 파싱된 RssItemDto 리스트 또는 파싱 실패 시 빈 리스트
     */
    public List<RssItemDto> parseRssFeed(String rssUrl) {
        try {
            // URL에 접속하고 XmlReader를 통해 피드 데이터를 읽습니다.
            // XmlReader는 다양한 인코딩 문제를 자동으로 처리합니다.
            URL feedUrl = new URL(rssUrl);
            SyndFeedInput input = new SyndFeedInput();
            
            try (XmlReader reader = new XmlReader(feedUrl)) {
                SyndFeed feed = input.build(reader);
                
                List<RssItemDto> dtoList = feed.getEntries().stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
                    // .limit(5); // 최신 5개만 반환하려면
                return dtoList;
            }
            
        } catch (IOException e) {
            // URL 접속 실패 또는 I/O 오류 (예: 404 Not Found)
            log.info("RSS URL 접근 오류 {} - {}: ", rssUrl, e.getMessage());
        } catch (FeedException e) {
            // XML 파싱 오류 (예: 잘못된 XML 구조)
            log.info("RSS 피드 파싱 오류 {} - {}: ", rssUrl, e.getMessage());
        } catch (Exception e) {
            // 기타 예외 처리
            log.info("알 수 없는 RSS 파싱 오류: {}", e.getMessage());
        }
        
        // 오류 발생 시 빈 리스트 반환
        return Collections.emptyList();
    }

    /**
     * Rome의 SyndEntry 객체를 내부 DTO로 변환하는 헬퍼 메서드
     */
    private RssItemDto convertToDto(SyndEntry entry) {
        RssItemDto dto = new RssItemDto();
        dto.setTitle(entry.getTitle());
        dto.setLink(entry.getLink());
        
        // Description은 SyndContent 객체체
        if (entry.getDescription() != null) {
            dto.setDescription(entry.getDescription().getValue());
        }
        
        // 날짜 정보 변환
        if (entry.getPublishedDate() != null) {
            dto.setPublishedDate(entry.getPublishedDate().toString()); 
        }
        return dto;
    }    
}
