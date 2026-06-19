package egovframework.portal.qna.mapper;

import egovframework.portal.qna.dto.QnaDTO;
import egovframework.portal.qna.dto.QnaFilter;
import egovframework.portal.qna.dto.QnaInsertDTO;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

@Mapper("qnaMapper")
public interface QnaMapper {
    List<QnaDTO> selectQnaPostListWithFilter(QnaFilter filter);
    QnaDTO selectQnaById(Long qnaOid);

    /**
     * Q&A 등록
     * @param qnaInsertDTO Q&A 정보
     * @return
     */
    int insertQna(QnaInsertDTO qnaInsertDTO);
    
    /**
     * Q&A 수정
     * @param qnaInsertDTO Q&A 정보
     * @return
     */
    int updateQna(QnaInsertDTO qnaInsertDTO);
    
    
    /**
     * Q&A 비밀번호 확인
     * @param qnaDTO Q&A 비밀번호 정보
     * @return
     */
    QnaDTO checkQnAPassword(QnaDTO qnaDTO);
}