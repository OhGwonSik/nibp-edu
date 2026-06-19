package egovframework.portal.notice.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.portal.notice.dto.NoticeDTO;
import egovframework.portal.notice.dto.NoticeFilter;
import egovframework.portal.notice.mapper.NoticeMapper;
import egovframework.portal.notice.service.NoticeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeServiceImpl extends EgovAbstractServiceImpl implements NoticeService {
    private final NoticeMapper noticeMapper;
    private final FileMapper fileMapper;

    @Override
    public PageInfo<?> selectNoticePostListWithFilter(NoticeFilter filter) {
        if (filter != null && filter.getPage() != null && filter.getSize() != null) {
            PageHelper.startPage(filter.getPage(), filter.getSize(), filter.getSortBy());
        }
        List<?> noticePostList = noticeMapper.selectNoticePostListWithFilter(filter);

        return new PageInfo<>(noticePostList);
    }

    @Override
    public NoticeDTO selectNoticeById(Long ntcOid) {
        if (ntcOid == null) {
            throw new IllegalArgumentException("공지사항 ID는 필수입니다.");
        }
        NoticeDTO noticePost = noticeMapper.selectNoticeById(ntcOid);

        // 해당 공지사항 첨부 파일 목록 조회
        EgovMap egovMap = new EgovMap();
        egovMap.put("tblNm", "ntc");      // 어떤 테이블의 첨부 파일인지
        egovMap.put("tblOid", ntcOid);           // 어떤 테이블의 어떤 pk의 첨부 파일인지
        List<FileDTO> attachFileList = fileMapper.selectAttachmentFileByTableNameAndTablePk(egovMap);

        // 해당 공지사항 첨부 파일 목록 DTO에 추가
        noticePost.setAttachments(attachFileList);

        // 이전글/다음글 조회
        NoticeDTO prevNotice = noticeMapper.selectPrevNotice(ntcOid);
        NoticeDTO nextNotice = noticeMapper.selectNextNotice(ntcOid);

        noticePost.setPrevNotice(prevNotice);
        noticePost.setNextNotice(nextNotice);

        return noticePost;
    }
}
