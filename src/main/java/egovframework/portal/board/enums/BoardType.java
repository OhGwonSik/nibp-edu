package egovframework.portal.board.enums;

import lombok.Getter;

public enum BoardType {
    // 일반 게시판
    COMMON_BOARD("COMMON", "일반게시판"),

    // 사용자 게시판
    USER_BOARD("USER", "사용자게시판"),

    // FAQ 게시판
    FAQ_BOARD("FAQ", "FAQ"),

    // QNA 게시판
    QNA_BOARD("QNA", "질문과답변"),

    // 포토갤러리 게시판
    PHOTO_GALLERY_BOARD("PHOTO", "포토갤러리게시판"),

    // 썸네일 게시판
    THUMBNAIL_BOARD("THUMBNAIL", "썸네일게시판"),

    // 동적 게시판
    DYNAMIC_BOARD("DYNAMIC", "동적게시판");

    @Getter
    private final String boardTypeCd;

    @Getter
    private final String bbsSeCd;

    BoardType(String boardTypeCd, String bbsSeCd) {
        this.boardTypeCd = boardTypeCd;
        this.bbsSeCd = bbsSeCd;
    }

    /**
     * 게시판 타입으로 BoardType enum을 찾습니다.
     * bbs 테이블의 bbs_se_cd 컬럼 값과 매핑 시 사용
     * @param bbsSeCd 게시판 타입 (예: "COMMON", "FAQ", "QNA" 등)
     * @return BoardType enum 또는 null
     */
    public static BoardType fromCode(String bbsSeCd) {
        if (bbsSeCd == null) {
            return null;
        }
        for (BoardType type : BoardType.values()) {
            if (type.getBoardTypeCd().equalsIgnoreCase(bbsSeCd)) {
                return type;
            }
        }
        return null;
    }
}
