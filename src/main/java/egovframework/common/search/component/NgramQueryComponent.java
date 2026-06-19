package egovframework.common.search.component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class NgramQueryComponent {

    /**
     * 검색어를 MariaDB FTS 불리언 모드에 적합한 2-gram 쿼리 문자열로 변환
     * * @param searchTerm 사용자가 입력한 검색어
     * @param nSize N-gram 크기 (기본값: 2)
     * @return MariaDB FTS 쿼리 문자열
     */
    public static String generateNgramQuery(String searchTerm, int nSize) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return "";
        }

        // 1. 공백을 기준으로 단어 분리
        String[] words = searchTerm.trim().split("\\s+");
        Set<String> ngramTokens = new HashSet<>();

        for (String word : words) {
            // 2. 각 단어를 N-gram 단위로 분해
            if (word.length() < nSize) {
                // 단어 길이가 N-size보다 작으면 단어 자체를 토큰으로 사용
                ngramTokens.add(word);
            } else {
                // 2-gram 생성 (2글자씩 슬라이딩)
                for (int i = 0; i <= word.length() - nSize; i++) {
                    String ngram = word.substring(i, i + nSize);
                    ngramTokens.add(ngram);
                }
            }
        }

        // 3. 중복 제거된 토큰 앞에 '+' 연산자를 붙여 불리언 쿼리 문자열 생성
        return ngramTokens.stream()
                          .map(token -> "+" + token) // '+'는 쿼리에서 필수 포함
                          .collect(Collectors.joining(" "));
    }

    public static String generateNgramQuery(String searchTerm) {
        return generateNgramQuery(searchTerm, 2);
    }
}