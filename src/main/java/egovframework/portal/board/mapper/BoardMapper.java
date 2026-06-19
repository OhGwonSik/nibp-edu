package egovframework.portal.board.mapper;

import egovframework.common.dto.BoardRequestDto;
import egovframework.common.file.domain.FileDTO;
import egovframework.portal.board.dto.*;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

@Mapper
public interface BoardMapper {

    /**
     * 동적 게시판 게시판 설정 정보 조회
     *
     * @param boardRequestDto BoardRequestDto
     */
    BoardDTO selectBoard(BoardRequestDto boardRequestDto);

    /**
     * 동적 게시판 게시글 목록 조회
     *
     * @param boardRequestDto BoardRequestDto
     */
    List<BoardPostDTO> selectBoardPostList(BoardRequestDto boardRequestDto);

    /**
     * 동적 게시판 게시글 목록 조회 - faq, qna
     *
     * @param boardRequestDto BoardRequestDto
     */
    List<BoardPostDTO> selectBoardPostListTypeB(BoardRequestDto boardRequestDto);
    
    /**
     * 동적 게시판 게시글 목록 조회 - 포토갤러리 게시판, 썸네일 게시판
     *
     * @param boardRequestDto BoardRequestDto
     */
    List<BoardPostDTO> selectBoardPostListTypeImage(BoardRequestDto boardRequestDto);
    
    /**
     * 동적 게시판 게시글 단일 목록 조회 - 포토갤러리 게시판, 썸네일 게시판
     *
     * @param boardRequestDto BoardRequestDto
     */
    BoardPostDTO selectBoardPostTypeImage(BoardRequestDto boardRequestDto);

    /**
     * 동적 게시판 게시글 단건 상세 조회
     *
     * @param boardRequestDto BoardRequestDto
     */
    BoardPostDTO selectBoardPostDetail(BoardRequestDto boardRequestDto);

    /**
     * 동적 게시판 게시글 단건 상세 조회 (답변 포함 - QnA용)
     *
     * @param boardRequestDto BoardRequestDto
     */
    BoardPostDTO selectBoardPostDetailWithAnsCn(BoardRequestDto boardRequestDto);

    /**
     * 동적 게시판 게시글 단건 상세 조회 (ID로)
     *
     * @param bbsPstOid 게시글 번호
     */
    BoardPostDTO selectBoardPostById(Long bbsPstOid);

    /**
     * 동적 게시판 다음 글 조회
     *
     * @param boardPostDTO 게시글 정보
     */
    BoardPostDTO selectNextBoardPost(BoardPostDTO boardPostDTO);

    /**
     * 동적 게시판 이전 글 조회
     *
     * @param boardPostDTO 게시글 정보
     */
    BoardPostDTO selectPrevBoardPost(BoardPostDTO boardPostDTO);

    /**
     * 동적 게시판 게시글 저장
     *
     * @param boardPostInsertDTO BoardPostInsertDTO
     */
    int insertBoardPost(BoardPostInsertDTO boardPostInsertDTO);
    
    /**
     * 동적 게시판 게시글 수정
     *
     * @param boardPostInsertDTO BoardPostInsertDTO
     */
    int updateBoardPost(BoardPostInsertDTO boardPostInsertDTO);
    
    int updateBoardPostUpDelYn(BoardPostInsertDTO boardPostInsertDTO);
    
    /**
     * 동적 게시판 댓글 목록 조회
     *
     * @param bbsPstOid 게시글 번호
     */
    List<BoardCommentDTO> selectBoardCommentList(Long bbsPstOid);

    /**
     * 동적 게시판 댓글 저장
     *
     * @param boardCommentDTO BoardCommentDTO
     */
    int insertBoardComment(BoardCommentDTO boardCommentDTO);

    /**
     * 동적 게시판 첨부파일 조회
     *
     * @param fileDTO 파일 정보
     */
    List<FileDTO> selectBoardAttachList(FileDTO fileDTO);

    /**
     * 동적 게시판 조회수 업데이트
     *
     * @param boardPostDTO 게시글 정보
     */
    int updateBoardInqCnt(BoardPostDTO boardPostDTO);
    
    /**
     * 동적 게시판 내 게시글 삭제 SOFT DELETE
     * @param boardPostDTO BoardPostDTO
     * */
    int deleteBoardPost(BoardPostDTO boardPostDTO);
    
    /**
     * 동적 게시판 내 게시글내 코멘트 삭제 SOFT DELETE
     * @param boardPostDTO BoardPostDTO
     * */
    int deleteBoardComment(BoardPostDTO boardPostDTO);
}
