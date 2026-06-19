package egovframework.portal.edudata.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.common.file.config.FileConfig;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.common.file.service.FileUploadService;
import egovframework.common.file.service.SftpTransferService;
import egovframework.portal.edudata.dto.EduDataFilter;
import egovframework.portal.edudata.dto.EdudataDTO;
import egovframework.portal.edudata.mapper.EdudataMapper;
import egovframework.portal.edudata.service.EdudataService;
import egovframework.portal.notice.service.impl.NoticeServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EdudataServiceImpl extends EgovAbstractServiceImpl implements EdudataService {
    private final EdudataMapper edudataMapper;
    private final FileUploadService fileUploadService;
    private final SftpTransferService sftpTransferService;
    private final FileConfig fileConfig;
    private final NoticeServiceImpl noticeServiceImpl;
    private final FileMapper fileMapper;
    
    @Override
    public PageInfo<?> selectEduDataPostListWithFilter(EduDataFilter filter) {
        if(filter != null && filter.getPage() != null && filter.getSize() != null){
            PageHelper.startPage(filter.getPage(), filter.getSize());
        }

        return PageInfo.of(edudataMapper.selectEduDataPostListWithFilter(filter));
    }

    @Override
    public EdudataDTO selectEdudataDetail(Long edudataNo){
    	if(edudataNo == null) {
    		throw new IllegalArgumentException("교육자료 ID는 필수입니다.");
    	}
    	
    	EdudataDTO edudataPost = edudataMapper.selectEduDataById(edudataNo);

        // 해당 교육자료 첨부 파일 목록 조회 (file 테이블에서)
        EgovMap egovMap = new EgovMap();
        egovMap.put("tblNm", "edu_data");     // 어떤 테이블의 첨부 파일인지
        egovMap.put("tblOid", edudataNo);           // 어떤 테이블의 어떤 pk의 첨부 파일인지

        log.debug("===== 첨부파일 조회 파라미터 =====");
        log.debug("tblNm: {}", egovMap.get("tblNm"));
        log.debug("tblOid: {}", egovMap.get("tblOid"));

        List<FileDTO> attachFileList = fileMapper.selectAttachmentFileByTableNameAndTablePk(egovMap);

        log.debug("조회된 첨부파일 개수: {}", attachFileList != null ? attachFileList.size() : 0);
        if (attachFileList != null && !attachFileList.isEmpty()) {
            log.debug("첫 번째 파일 정보: {}", attachFileList.get(0));
        }

        // 해당 교육자료 첨부 파일 목록 DTO에 추가
        edudataPost.setAttachments(attachFileList);
    	
    	EdudataDTO prevEduData = edudataMapper.selectEduDataPrevNotice(edudataNo);
    	EdudataDTO nextEduData = edudataMapper.selectEduDataNextNotice(edudataNo);
    	
    	edudataPost.setPrevEduData(prevEduData);
    	edudataPost.setNextEduData(nextEduData);
    	
        return edudataPost;
    }
}
