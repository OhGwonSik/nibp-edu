package egovframework.admin.admin600.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin600.domain.Admin602DetailDTO;
import egovframework.admin.admin600.domain.Admin602SaveDTO;
import egovframework.admin.admin600.domain.Admin602VO;
import egovframework.admin.admin600.mapper.Admin602Mapper;
import egovframework.admin.admin600.service.Admin602Service;
import egovframework.common.content.ContentProcessService;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.domain.FileDTO;
import egovframework.common.file.mapper.FileMapper;
import egovframework.common.file.service.FileService;
import egovframework.common.util.SecurityUtil;
import egovframework.portal.main.service.MainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin602ServiceImpl extends EgovAbstractServiceImpl implements Admin602Service {
    private final Admin602Mapper admin602Mapper;
    private final FileService fileService;
    private final FileMapper fileMapper;
    private final ContentProcessService contentProcessService;
    private final MainService mainService;

    private static final String TABLE_EDU_DATA = "edu_data";

    @Override
    public PageInfo<Admin602VO> selectEduDataList(EgovMap egovMap) {
        int pageNum = Integer.parseInt(String.valueOf(egovMap.get("pageNum") == null ? 1 : egovMap.get("pageNum")));
        int pageSize = Integer.parseInt(String.valueOf(egovMap.get("pageSize") == null ? 10 : egovMap.get("pageSize")));

        PageHelper.startPage(pageNum, pageSize);
        List<Admin602VO> list = admin602Mapper.selectEduDataList(egovMap);
        return new PageInfo<>(list);
    }

    @Override
    public Admin602DetailDTO selectEduData(Long eduDataOid) {
        Admin602VO eduData = admin602Mapper.selectEduData(eduDataOid);
        if (eduData == null) {
            return null;
        }

        Admin602DetailDTO detailDTO = new Admin602DetailDTO();

        // 교육 자료 상세
        detailDTO.setEduDataOid(eduDataOid);
        detailDTO.setEduDataNm(eduData.getEduDataNm());
        detailDTO.setEduDataCn(eduData.getEduDataCn());
        detailDTO.setCtgry(eduData.getCtgry());
        detailDTO.setBgngDt(eduData.getBgngDt());
        detailDTO.setEndDt(eduData.getEndDt());
        detailDTO.setUpendFixYn(eduData.getUpendFixYn());
        detailDTO.setUpendFixBgngDt(eduData.getUpendFixBgngDt());
        detailDTO.setUpendFixEndDt(eduData.getUpendFixEndDt());
        detailDTO.setOpenYn(eduData.getOpenYn());
        detailDTO.setUseYn(eduData.getUseYn());
        detailDTO.setInqCnt(eduData.getInqCnt());
        detailDTO.setRegId(eduData.getRegId());
        detailDTO.setRegDt(eduData.getRegDt());
        detailDTO.setMdfcnId(eduData.getMdfcnId());
        detailDTO.setMdfcnDt(eduData.getMdfcnDt());

        // 공통 파일 테이블에서 첨부파일 조회 (ATTACHMENT 타입)
        EgovMap attachEgovMap = new EgovMap();
        attachEgovMap.put("tblNm", TABLE_EDU_DATA);
        attachEgovMap.put("tblOid", eduDataOid);
        List<FileDTO> attachList = fileMapper.selectAttachmentFileByTableNameAndTablePk(attachEgovMap);
        detailDTO.setAttachList(attachList);

        // 공통 파일 테이블에서 인라인 이미지 조회 (INLINE 타입)
        List<FileDTO> inlineList = fileMapper.selectInlineFileByTableNameAndTablePk(attachEgovMap);
        detailDTO.setInlineList(inlineList);

        return detailDTO;
    }

    @Override
    public List<String> selectEduDataCategoryList() {
        return admin602Mapper.selectEduDataCategoryList();
    }

    /**
     * 교육자료 저장
     * 1. DTO에서 기본 정보 추출
     * 2. FileService.processFiles로 파일 처리 (CKEditor 본문 처리 + 파일 업로드)
     * 3. 기본 정보 DB 저장
     * 4. FileService.saveFileMeta로 파일 메타데이터 저장 (ATTACHMENT와 INLINE 분리)
     */
    @Transactional
    @Override
    public int insertEduData(EgovMap egovMap) throws IOException {
        Admin602SaveDTO dto = (Admin602SaveDTO) egovMap.get("admin602SaveDTO");
        @SuppressWarnings("unchecked")
        List<MultipartFile> uploadFiles = (List<MultipartFile>) egovMap.get("uploadFiles");
        
        if (dto == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "요청 데이터가 올바르지 않습니다.");
        }

        String userId = SecurityUtil.getUser().getUserId();
        egovMap.clear();
        Admin602SaveDTO.populateDtoFields(egovMap, dto);
        egovMap.put("regId", userId);
        egovMap.put("mdfcnId", userId);

        // FileService.processFiles로 파일 처리 (CKEditor 본문 처리 + 파일 업로드)
        egovMap.put("path", "edu-datas");
        egovMap.put("content", dto.getEduDataCn());
        egovMap.put("uploadFiles", uploadFiles);

        // contents_text 생성
        String html = dto.getEduDataCn();
        String text = Jsoup.parse(html == null ? "" : html).text();
        text = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
        egovMap.put("eduDataCnTxt", text);

        // DTO의 attachedFiles와 editorFiles를 FileService가 처리할 수 있는 형태로 변환
        if (!CollectionUtils.isEmpty(dto.getAttachedFiles())) {
            egovMap.put("attachedFiles", fileService.convertAttachedFileDtoToMap(dto.getAttachedFiles()));
        }
        if (!CollectionUtils.isEmpty(dto.getEditorFiles())) {
            egovMap.put("editorFiles", fileService.convertAttachedFileDtoToMap(dto.getEditorFiles()));
        }

        fileService.processFiles(egovMap);

        // 본문 이미지 리사이징 처리
        egovMap.put("eduDataCn", contentProcessService.processHtmlContent((String) egovMap.get("content")));

        // 기본 정보 DB 저장
        int result = admin602Mapper.insertEduData(egovMap);
        if (result == 0) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육 자료 저장 실패");
        }

        Long eduDataOid = (Long) egovMap.get("eduDataOid");
        if (eduDataOid == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육자료 번호 생성 실패");
        }

        // 파일 메타데이터 저장 (ATTACHMENT와 INLINE 분리)
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> attachedFiles = (List<Map<String, Object>>) egovMap.get("attachedFiles");
        if (!CollectionUtils.isEmpty(attachedFiles)) {
            fileService.saveFilesByType(attachedFiles, eduDataOid, userId, TABLE_EDU_DATA);
        }

        // 교육자료 캐시 무효화
        mainService.evictEduCache();

        return result;
    }

    /**
     * 교육자료 수정
     * 1. DTO에서 기본 정보 추출
     * 2. FileService.processFiles로 파일 처리
     * 3. 기본 정보 DB 업데이트
     * 4. 삭제할 파일 처리
     * 5. 새 파일 메타데이터 저장 (기존 파일은 유지하고 새 파일만 추가)
     */
    @Transactional
    @Override
    public int updateEduData(EgovMap egovMap) throws IOException {
        Admin602SaveDTO dto = (Admin602SaveDTO) egovMap.get("admin602SaveDTO");
        @SuppressWarnings("unchecked")
        List<MultipartFile> uploadFiles = (List<MultipartFile>) egovMap.get("uploadFiles");
        
        if (dto == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "요청 데이터가 올바르지 않습니다.");
        }

        String userId = SecurityUtil.getUser().getUserId();
        egovMap.clear();
        Admin602SaveDTO.populateDtoFields(egovMap, dto);
        egovMap.put("mdfcnId", userId);

        Long eduDataOid = dto.getEduDataOid();
        if (eduDataOid == null) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육자료 번호가 없습니다.");
        }

        // FileService.processFiles로 파일 처리
        egovMap.put("path", "edu-datas");
        egovMap.put("content", dto.getEduDataCn());
        egovMap.put("uploadFiles", uploadFiles);
        egovMap.put("regId", userId);

        // contents_text 생성
        String html = dto.getEduDataCn();
        String text = Jsoup.parse(html == null ? "" : html).text();
        text = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
        egovMap.put("eduDataCnTxt", text);

        if (!CollectionUtils.isEmpty(dto.getAttachedFiles())) {
            egovMap.put("attachedFiles", fileService.convertAttachedFileDtoToMap(dto.getAttachedFiles()));
        }
        if (!CollectionUtils.isEmpty(dto.getEditorFiles())) {
            egovMap.put("editorFiles", fileService.convertAttachedFileDtoToMap(dto.getEditorFiles()));
        }

        fileService.processFiles(egovMap);

        // 본문 이미지 리사이징 처리
        egovMap.put("eduDataCn", contentProcessService.processHtmlContent((String) egovMap.get("content")));

        // 기본 정보 DB 업데이트
        int result = admin602Mapper.updateEduData(egovMap);
        if (result == 0) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육 자료 수정 실패");
        }

        // 삭제할 파일 처리
        if (!CollectionUtils.isEmpty(dto.getDeleteAttachNos())) {
            fileService.deleteFilesByFileNos(dto.getDeleteAttachNos(), userId);
        }
        if (!CollectionUtils.isEmpty(dto.getDeleteEditorAttachNos())) {
            fileService.deleteFilesByFileNos(dto.getDeleteEditorAttachNos(), userId);
        }

        // 새 파일이 있으면 기존 파일은 유지하고 새 파일만 추가 저장
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> attachedFiles = (List<Map<String, Object>>) egovMap.get("attachedFiles");
        if (!CollectionUtils.isEmpty(attachedFiles)) {
            // 새 파일만 추가 저장 (기존 파일은 유지)
            fileService.saveFilesByType(attachedFiles, eduDataOid, userId, TABLE_EDU_DATA);
        }

        // 교육자료 캐시 무효화
        mainService.evictEduCache();

        return result;
    }


    @Override
    public void updateEduDataInqCnt(Long eduDataOid) {
        admin602Mapper.updateEduDataInqCnt(eduDataOid);
    }

    @Override
    public int deleteEduData(Long eduDataOid) {
        String userId = SecurityUtil.getUser().getUserId();

        EgovMap egovMap = new EgovMap();
        egovMap.put("eduDataOid", eduDataOid);
        egovMap.put("mdfcnId", userId);

        int deleteEduDataResult = admin602Mapper.deleteEduData(egovMap);
        if (deleteEduDataResult == 0) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR, "교육 자료 삭제 실패");
        }

        // 공통 파일 테이블에서 파일 삭제
        fileService.deleteFilesByTable(TABLE_EDU_DATA, eduDataOid, userId);

        // 교육자료 캐시 무효화
        mainService.evictEduCache();

        return deleteEduDataResult;
    }
}
