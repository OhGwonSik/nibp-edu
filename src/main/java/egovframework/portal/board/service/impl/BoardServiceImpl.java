package egovframework.portal.board.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.common.constant.Constants;
import egovframework.common.content.ContentProcessService;
import egovframework.common.dto.BoardRequestDto;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.common.file.service.FileService;
import egovframework.common.util.SecurityUtil;
import egovframework.portal.board.domain.BoardFilter;
import egovframework.portal.board.dto.BoardCommentDTO;
import egovframework.portal.board.dto.BoardDTO;
import egovframework.portal.board.dto.BoardPostDTO;
import egovframework.portal.board.dto.BoardPostInsertDTO;
import egovframework.portal.board.enums.BoardType;
import egovframework.portal.board.mapper.BoardMapper;
import egovframework.portal.board.service.BoardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.jsoup.Jsoup;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.transaction.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class BoardServiceImpl extends EgovAbstractServiceImpl implements BoardService {

    private final BoardMapper boardMapper;
    private final PasswordEncoder passwordEncoder;
	private final FileService fileService;
    private final FileMapper fileMapper;
    private final ContentProcessService contentProcessService;
    private static final String TABLE_BOARD_POST = "bbs_pst";

    @Override
    public BoardDTO selectBoard(BoardRequestDto boardRequestDto) {
        return boardMapper.selectBoard(boardRequestDto);
    }

    @Override
    public PageInfo<?> selectBoardPostListWithFilter(BoardRequestDto boardRequestDto, BoardFilter filter) {
        // 게시판 정보 조회
        BoardDTO boardInfo = boardMapper.selectBoard(boardRequestDto);

        // 페이징 설정
        if(filter != null && filter.getPage() != null && filter.getSize() != null){
            PageHelper.startPage(filter.getPage(), filter.getSize());
        }

        // 결과 페이징 리스트
        List<?> resultList;

        // 게시판 타입에 따른 분기 처리
        if (boardInfo != null && boardInfo.getBbsSeCd() != null) {
            BoardType bbsSeCd = BoardType.fromCode(boardInfo.getBbsSeCd());
            if (bbsSeCd != null) {
                switch (bbsSeCd) {
                    case COMMON_BOARD, USER_BOARD, FAQ_BOARD:
                        // 일반 게시판, 사용자 게시판
                        resultList = boardMapper.selectBoardPostList(boardRequestDto);
                        break;
                    case QNA_BOARD:
                        // FAQ, QnA
                        resultList = boardMapper.selectBoardPostListTypeB(boardRequestDto);
                        break;
                    case PHOTO_GALLERY_BOARD, THUMBNAIL_BOARD:
                        // 포토갤러리 게시판, 썸네일 게시판
                        resultList = boardMapper.selectBoardPostListTypeImage(boardRequestDto);
                        break;
                    default:
                        // 기본 처리
                        resultList = boardMapper.selectBoardPostList(boardRequestDto);
                        break;
                }
            } else {
                // 게시판 타입이 null인 경우
                resultList = boardMapper.selectBoardPostList(boardRequestDto);
            }
        } else {
            // 게시판 정보가 없는 경우
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "게시판 정보가 존재하지 않습니다.");
        }

        return PageInfo.of(resultList);
    }

    @Override
    public BoardPostDTO selectBoardPostDetail(BoardRequestDto boardRequestDto) {
        // 게시판 정보 조회
        BoardDTO boardInfo = boardMapper.selectBoard(boardRequestDto);

        if (boardInfo == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "게시판 정보가 존재하지 않습니다.");
        }

        // 게시판 타입에 따른 분기 처리
        BoardPostDTO post;
        BoardType bbsSeCd = BoardType.fromCode(boardInfo.getBbsSeCd());

        if (bbsSeCd != null) {
            switch (bbsSeCd) {
                case QNA_BOARD:
                    // QnA
                    post = boardMapper.selectBoardPostDetailWithAnsCn(boardRequestDto);
                    break;
                case PHOTO_GALLERY_BOARD, THUMBNAIL_BOARD:
                    // 포토갤러리 게시판, 썸네일 게시판
                	post = boardMapper.selectBoardPostTypeImage(boardRequestDto);
                    break;
                default:
                    // 일반 게시판
                    post = boardMapper.selectBoardPostDetail(boardRequestDto);
                    break;
            }
        } else {
            post = boardMapper.selectBoardPostDetail(boardRequestDto);
        }

        if (post == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "게시글이 존재하지 않습니다.");
        }

        // 해당 게시글 첨부 파일 목록 조회
        if (boardInfo.getFileUldCnt() != null && boardInfo.getFileUldCnt() > 0) {
            EgovMap egovMap = new EgovMap();
            egovMap.put("tblNm", "bbs_pst");              // 어떤 테이블의 첨부 파일인지
            egovMap.put("tblOid", boardRequestDto.getBbsPstOid());    // 어떤 테이블의 어떤 pk의 첨부 파일인지
            List<FileDTO> attachFileList = fileMapper.selectAttachmentFileByTableNameAndTablePk(egovMap);

            // 해당 게시글 첨부 파일 목록 DTO에 추가
            post.setAttachments(attachFileList);
        }

        return post;
    }

    @Override
    public BoardPostDTO selectBoardPostById(Long bbsPstOid) {
        if (bbsPstOid == null) {
            throw new IllegalArgumentException("게시글 번호는 필수입니다.");
        }

        return boardMapper.selectBoardPostById(bbsPstOid);
    }

    @Override
    public BoardPostDTO selectPrevBoardPost(BoardPostDTO boardPostDTO) {
        return boardMapper.selectPrevBoardPost(boardPostDTO);
    }

    @Override
    public BoardPostDTO selectNextBoardPost(BoardPostDTO boardPostDTO) {
        return boardMapper.selectNextBoardPost(boardPostDTO);
    }

    @Transactional
    @Override
    public void insertBoardPost(BoardPostInsertDTO boardPostInsertDTO, List<MultipartFile> files, MultipartFile thumbnailFile) {
        try {
        	// 썸네일 먼저 처리
        	String userId = Constants.SYSTEM_ID;
        	String userNm = boardPostInsertDTO.getWrtrNm();
        	Long userOid = null;
        	if(SecurityUtil.getAuthentication() != null && SecurityUtil.getAuthentication().isAuthenticated() && SecurityUtil.getUser() != null) {
        		userId = SecurityUtil.getUser().getUserId();
        		userNm = SecurityUtil.getUser().getUserNmKorn();
        		userOid = SecurityUtil.getUser().getUserOid();
        	}

            if(boardPostInsertDTO.getWrtrNm() == null) {
                boardPostInsertDTO.setWrtrNm(userNm);
            }

            if(userOid != null) {
                boardPostInsertDTO.setUserOid(userOid);
            }

            EgovMap thumbnailMap = new EgovMap();

        	if(thumbnailFile != null && !thumbnailFile.isEmpty()) {
        		thumbnailMap.put("path", "board"); // 공통 파일 경로 지정
        		thumbnailMap.put("uploadFiles", Collections.singletonList(thumbnailFile));
        		thumbnailMap.put("thmbYn", "Y");
        		thumbnailMap.put("fileType", "THUMBNAIL");
                thumbnailMap.put("regId", userId);
                thumbnailMap.put("mdfcnId", userId);

                //파일/본문 정규화
                fileService.processFiles(thumbnailMap);
        	}

            EgovMap egovMap = new EgovMap();
            egovMap.put("path", "board"); // 공통 파일 경로 지정
            egovMap.put("uploadFiles", files);
            egovMap.put("attachedFiles", boardPostInsertDTO.getAttachedFiles());
            egovMap.put("editorFiles", boardPostInsertDTO.getEditorFiles());
            egovMap.put("regId", userId);
            egovMap.put("mdfcnId", userId);
            egovMap.put("content", boardPostInsertDTO.getBbsPstCn());

            // 1) 파일/본문 정규화 (임시 → 실제 경로 이동, CKEditor 본문 치환)
            fileService.processFiles(egovMap);

        	//파일 처리
            boardPostInsertDTO.setBbsPstCn(contentProcessService.processHtmlContent((String) egovMap.get("content")));

            // contents_text 생성
            String html = boardPostInsertDTO.getBbsPstCn();
            String text = Jsoup.parse(html == null ? "" : html).text();
            text = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
            boardPostInsertDTO.setBbsPstCnTxt(text);

            // 비밀번호 암호화 처리
            encodePasswordIfPresent(boardPostInsertDTO);

            // 게시글 저장
            savePost(boardPostInsertDTO);

            // 게시글 번호 검증
            Long bbsPstOid = validateBbsPstOid(boardPostInsertDTO.getBbsPstOid());

            if (bbsPstOid == 0) {
                throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "게시글 저장 에러");
            }

            // 3) file 메타 기록: 방금 생성된 bbsPstOid tablePk로 연결 (썸네일)
            if(thumbnailFile != null && !thumbnailFile.isEmpty()) {
                thumbnailMap.put("tblNm", TABLE_BOARD_POST);
                thumbnailMap.put("tblOid", bbsPstOid);
                fileService.saveFileMeta(thumbnailMap);
            }

            // 4) file 메타 기록: 방금 생성된 bbsPstOid tablePk로 연결 (파일 / 사진)
            egovMap.put("tblNm", TABLE_BOARD_POST);
            egovMap.put("tblOid", bbsPstOid);
            fileService.saveFileMeta(egovMap);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("게시글 저장 중 오류 발생", e);
            throw new BusinessException(ErrorCode.DATABASE_ERROR, "게시글 저장 중 오류 발생");
        }
    }

	@Override
	public void updateBoardPost(BoardPostInsertDTO boardPostInsertDTO, List<MultipartFile> files,
			MultipartFile thumbnailFile) {
		try {
            String userId = "SYSTEM";
            String userNm = boardPostInsertDTO.getWrtrNm();
            Long userOid = null;
            if(SecurityUtil.getAuthentication() != null && SecurityUtil.getAuthentication().isAuthenticated() && SecurityUtil.getUser() != null) {
                userId = SecurityUtil.getUser().getUserId();
                userNm = SecurityUtil.getUser().getUserNmKorn();
                userOid = SecurityUtil.getUser().getUserOid();
            }

            boardPostInsertDTO.setMdfcnId(userId);

            if(boardPostInsertDTO.getWrtrNm() == null) {
                boardPostInsertDTO.setWrtrNm(userNm);
            }

            if(userOid != null) {
                boardPostInsertDTO.setUserOid(userOid);
            }

            // 3. 파일 처리를 위한 공통 설정값 준비
            Long bbsPstOid = boardPostInsertDTO.getBbsPstOid();

            EgovMap commonMap = new EgovMap();
            commonMap.put("tblNm", TABLE_BOARD_POST);
            commonMap.put("tblOid", bbsPstOid);
            commonMap.put("path", "board");
            commonMap.put("regId", userId);
            commonMap.put("mdfcnId", userId);

            // 5. [일반/에디터 파일 처리] Raw, Chunk, Editor 중 하나라도 있으면 수행
            boolean hasRaw = (files != null && !files.isEmpty());
            boolean hasChunk = !CollectionUtils.isEmpty(boardPostInsertDTO.getAttachedFiles());
            boolean hasEditor = !CollectionUtils.isEmpty(boardPostInsertDTO.getEditorFiles());

            if (hasRaw || hasChunk || hasEditor) {

                EgovMap fileMap = new EgovMap();
                fileMap.putAll(commonMap);

                fileMap.put("uploadFiles", files); // 일반 파일 (List)
                fileMap.put("attachedFiles", boardPostInsertDTO.getAttachedFiles()); // Chunk 메타
                fileMap.put("editorFiles", boardPostInsertDTO.getEditorFiles()); // 에디터 메타
                fileMap.put("content", boardPostInsertDTO.getBbsPstCn());

                // fileType, thumbnailYn은 공통 서비스 기본값 사용 ('ATTACHMENT', 'N')

                fileService.processFiles(fileMap); // 파일 정규화

                boardPostInsertDTO.setBbsPstCn(contentProcessService.processHtmlContent((String) fileMap.get("content")));

                fileService.saveFileMeta(fileMap); // DB 메타 저장
            }

            // contents_text 생성
            String html = boardPostInsertDTO.getBbsPstCn();
            String text = Jsoup.parse(html == null ? "" : html).text();
            text = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
            boardPostInsertDTO.setBbsPstCnTxt(text);

            // 1. 비밀번호 암호화 및 게시글 정보 Update
            encodePasswordIfPresent(boardPostInsertDTO);
            if (boardMapper.updateBoardPost(boardPostInsertDTO) == 0) {
                throw new BusinessException(ErrorCode.DATABASE_ERROR, "게시글 수정 실패 (대상 없음)");
            }
            
            if(boardPostInsertDTO.getUpBbsPstOid() != null) {
                if(boardMapper.updateBoardPostUpDelYn(boardPostInsertDTO) == 0) {
                	throw new BusinessException(ErrorCode.DATABASE_ERROR, "게시글 수정 실패 (대상 없음)");
                }
            }
            // 2. 삭제 대상 파일(일반+썸네일+에디터) 일괄 삭제 처리
            List<Long> delIds = new ArrayList<>();

            // 일반/썸네일 파일 삭제 목록 체크
            if (!CollectionUtils.isEmpty(boardPostInsertDTO.getDeleteAttachNos())) {
                delIds.addAll(boardPostInsertDTO.getDeleteAttachNos());
            }

            // 에디터 이미지 삭제 목록 체크
            if (!CollectionUtils.isEmpty(boardPostInsertDTO.getDeleteEditorAttachNos())) {
                delIds.addAll(boardPostInsertDTO.getDeleteEditorAttachNos());
            }

            if (!delIds.isEmpty()) {
                fileService.deleteFilesByFileNos(delIds, userId);
            }

            // 4. [썸네일 처리] 파일이 넘어온 경우에만 수행 (다른 게시판 영향 없음)
            if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
                EgovMap thumbMap = new EgovMap();
                thumbMap.putAll(commonMap);

                // 단일 파일을 리스트로 감싸서 전달 (ClassCastException 방지 필수)
                thumbMap.put("uploadFiles", Collections.singletonList(thumbnailFile));

                thumbMap.put("thmbYn", "Y");
                thumbMap.put("fileType", "THUMBNAIL");

                fileService.processFiles(thumbMap); // 파일 물리 저장
                fileService.saveFileMeta(thumbMap); // DB 메타 저장
            }

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("게시글 수정 중 오류 발생", e);
            throw new BusinessException(ErrorCode.DATABASE_ERROR, "게시글 수정 중 오류 발생");
        }
    }

    private void encodePasswordIfPresent(BoardPostInsertDTO boardPostInsertDTO) {
        String rawPassword = boardPostInsertDTO.getWrtrPw();
        if (StringUtils.hasText(rawPassword)) {
            boardPostInsertDTO.setWrtrPw(passwordEncoder.encode(rawPassword));
        } else {
            boardPostInsertDTO.setWrtrPw(null);
        }
    }

    private void savePost(BoardPostInsertDTO boardPostInsertDTO) {
        int result = boardMapper.insertBoardPost(boardPostInsertDTO);
        if (result == 0) {
            throw new BusinessException(ErrorCode.DATABASE_ERROR, "게시글 저장에 실패했습니다.");
        }
    }

    private Long validateBbsPstOid(Long bbsPstOid) {
        if (bbsPstOid == null) {
            throw new BusinessException(ErrorCode.DATABASE_ERROR, "게시글 번호 생성 실패");
        }
        return bbsPstOid;
    }

    @Override
    public int insertBoardComment(BoardCommentDTO boardCommentDTO) {
        int count = boardMapper.insertBoardComment(boardCommentDTO);
        return count;
    }

    @Override
    public List<BoardCommentDTO> selectBoardCommentList(BoardPostDTO boardPostDTO) {
        return boardMapper.selectBoardCommentList(boardPostDTO.getBbsPstOid());
    }

	@Override
	public List<FileDTO> selectBoardAttachList(FileDTO fileDTO) {
		return boardMapper.selectBoardAttachList(fileDTO);
	}

	@Override
	public void updateBoardInqCnt(BoardPostDTO boardPostDTO) {
		boardMapper.updateBoardInqCnt(boardPostDTO);
	}

	@Override
	public Boolean checkBoardPassword(Long bbsPstOid, String password) {
		if (bbsPstOid == null) {
			throw new IllegalArgumentException("게시글 번호는 필수입니다.");
		}
		if (password == null || password.trim().isEmpty()) {
			throw new IllegalArgumentException("비밀번호는 필수입니다.");
		}

		BoardPostDTO post = boardMapper.selectBoardPostById(bbsPstOid);
		if (post == null) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "게시글이 존재하지 않습니다.");
		}

		// 저장되어있는 비밀번호 (암호화되어있음)
		String dbPassword = post.getWrtrPw();
		if (dbPassword == null) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "비밀번호가 존재하지 않습니다.");
		}

		// 저장된 패스워드 / 입력한 패스워드 비교
		return passwordEncoder.matches(password, dbPassword);
	}

	@Override
	public int deleteBoardPostAndComment(List<BoardPostDTO> boardPostDTO) {
		int count = 0;
		String userId = SecurityUtil.getUser().getUserId();

		for(BoardPostDTO param : boardPostDTO) {
			param.setMdfcnId(userId);

			if(param.getBbsPstOid() != null || param.getBbsCmntOid() != null) {
				boardMapper.deleteBoardComment(param);
			}

			count = boardMapper.deleteBoardPost(param);
			if(count == 0) {
				throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "게시글 삭제를 실패하였습니다.");
			}
		}

		return count;
	}

	@Override
	public int deleteBoardComment(BoardPostDTO boardPostDTO) {
		int count = 0;
		count = boardMapper.deleteBoardComment(boardPostDTO);
		if(count == 0) {
			throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "댓글 삭제 실패하였습니다.");
		}
		return count;
	}
}
