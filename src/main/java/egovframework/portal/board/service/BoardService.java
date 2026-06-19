package egovframework.portal.board.service;

import com.github.pagehelper.PageInfo;
import egovframework.common.dto.BoardRequestDto;
import egovframework.common.file.domain.FileDTO;
import egovframework.portal.board.domain.BoardFilter;
import egovframework.portal.board.dto.BoardCommentDTO;
import egovframework.portal.board.dto.BoardDTO;
import egovframework.portal.board.dto.BoardPostDTO;
import egovframework.portal.board.dto.BoardPostInsertDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface BoardService {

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
     * @param filter BoardFilter
     */
    PageInfo<?> selectBoardPostListWithFilter(BoardRequestDto boardRequestDto, BoardFilter filter);

    /**
     * 동적 게시판 게시글 단건 상세 조회
     *
     * @param boardRequestDto BoardRequestDto
     */
    BoardPostDTO selectBoardPostDetail(BoardRequestDto boardRequestDto);

    /**
     * 동적 게시판 게시글 단건 상세 조회 (ID로)
     *
     * @param bbsPstOid 게시글 번호
     * @return BoardPostDTO
     */
    BoardPostDTO selectBoardPostById(Long bbsPstOid);

    /**
     * 동적 게시판 다음 글 조회
     *
     * @param boardPostDTO BoardPostDTO
     */
    BoardPostDTO selectNextBoardPost(BoardPostDTO boardPostDTO);

    /**
     * 동적 게시판 이전 글 조회
     *
     * @param boardPostDTO BoardPostDTO
     */
    BoardPostDTO selectPrevBoardPost(BoardPostDTO boardPostDTO);

    /**
     * 동적 게시판 게시글 저장 (파일 업로드, 캡차 지원)
     *
     * @param boardPostInsertDTO BoardPostInsertDTO
     * @param files 첨부파일 목록
     * @param thumbnailFile 첨부파일 목록
     */
    void insertBoardPost(BoardPostInsertDTO boardPostInsertDTO, List<MultipartFile> files, MultipartFile thumbnailFile);
    
    /**
     * 동적 게시판 게시글 수정 (파일 업로드, 캡차 지원)
     *
     * @param boardPostInsertDTO BoardPostInsertDTO
     * @param files 첨부파일 목록
     * @param thumbnailFile 첨부파일 목록
     */
    void updateBoardPost(BoardPostInsertDTO boardPostInsertDTO, List<MultipartFile> files, MultipartFile thumbnailFile);
    

    /**
     * 동적 게시판 댓글 목록 조회
     *
     * @param boardPostDTO BoardPostDTO
     */
    List<BoardCommentDTO> selectBoardCommentList(BoardPostDTO boardPostDTO);

    /**
     * 동적 게시판 댓글 저장
     *
     * @param boardCommentDTO BoardCommentDTO
     */
    int insertBoardComment(BoardCommentDTO boardCommentDTO);
    
    /**
     * 동적 게시판 댓글 삭제
     * */
    int deleteBoardComment(BoardPostDTO boardPostDTO);

    /**
     * 동적 게시판 첨부파일 조회
     *
     * @param fileDTO FileDTO
     */
    List<FileDTO> selectBoardAttachList(FileDTO fileDTO);

    /**
     * 동적 게시판 조회수 업데이트
     *
     * @param boardPostDTO 게시글 정보
     */
    void updateBoardInqCnt(BoardPostDTO boardPostDTO);

    /**
     * 동적 게시판 비밀번호 확인
     *
     * @param bbsPstOid 게시글 번호
     * @param password 비밀번호
     * @return Boolean
     */
    Boolean checkBoardPassword(Long bbsPstOid, String password);
    
    /**
     * 동적 게시판 게시글, 댓글 삭제
     *
     * @param boardPostDTO 게시글 정보
     * */
    int deleteBoardPostAndComment(List<BoardPostDTO> boardPostDTO);
}
