package egovframework.admin.admin100.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import egovframework.admin.admin100.domain.*;
import egovframework.admin.admin100.mapper.Admin101Mapper;
import egovframework.admin.admin100.service.Admin101Service;
import egovframework.common.auth.domain.CheckUserEmailRequestDto;
import egovframework.common.component.AESComponent;
import egovframework.common.file.mapper.FileMapper;
import egovframework.common.file.service.FileService;
import egovframework.common.util.CommonUtil;
import egovframework.common.util.CryptoUtil;
import egovframework.common.util.MaskingUtil;
import egovframework.common.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class Admin101ServiceImpl extends EgovAbstractServiceImpl implements Admin101Service {
	private final Admin101Mapper admin101Mapper;
	private final FileMapper fileMapper;
	private final FileService fileService;
    private final MaskingUtil maskingUtil;
	private final CryptoUtil cryptoUtil;
	private final AESComponent aesComponent;

	private static final String TABLE_USER = "user";
	private static final String CERTIFICATE_PATH = "certificate";

	@Override
	public PageInfo<Admin101ResponseDto> selectUserWithFilter(Admin101filterDto filter) {
		if(filter.getPage() != null && filter.getPage() > 0 && filter.getSize() != null && filter.getSize() > 0) {
			PageHelper.startPage(filter.getPage(), filter.getSize(), filter.getSortBy());
		}
		
		if(filter.getMpno() != null) {
			filter.setMpno(filter.getMpno().trim().replaceAll("-", ""));
		}
		
		List<Admin101ResponseDto> userList = admin101Mapper.selectUserWithFilter(filter, aesComponent.getSecretKey());
		
		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			List<Admin101ResponseDto> maskedList = new ArrayList<>();
			maskedList = maskingUtil.maskList(userList);
			return new PageInfo<>(maskedList);
		}
		return new PageInfo<>(userList);
	}

	@Override
	public Admin101_1ResponseUserDetailDto selectAdmin101_1UserDetail(Admin101_1ReqeustUserDetailDto admin101_1RequestUserDetailDto) {
		Admin101_1ResponseUserDetailDto result = admin101Mapper.selectAdmin101_1UserDetail(admin101_1RequestUserDetailDto, aesComponent.getSecretKey());

		// 수료증 조회
		// EgovMap egovMap = new EgovMap();
		// egovMap.put("tblNm", TABLE_USER);
		// egovMap.put("tblOid", result.getUserOid());
		// List<FileDTO> certificateFileList = fileMapper.selectInlineFileByTableNameAndTablePk(egovMap);

		if(SecurityUtil.getUser() != null && "N".equals(SecurityUtil.getUser().getPrvcUseYn())) {
			Admin101_1ResponseUserDetailDto maskedResult = new Admin101_1ResponseUserDetailDto();
			maskedResult = maskingUtil.mask(result);
			// maskedResult.setCertificateFileList(certificateFileList);
			return maskedResult;
		}

		// result.setCertificateFileList(certificateFileList);

		return result;
	}

	@Override
	public boolean checkUserEmail(CheckUserEmailRequestDto checkEmailRequestDto) {
		Integer result = admin101Mapper.checkUserEmail(checkEmailRequestDto, aesComponent.getSecretKey());
		return result != null && result > 0;
	}

	@Override
	@Transactional
	public Admin101_1ResponseUserDetailDto updateAdmin101UserDetail(Admin101_1UpdateUserDetailDto admin101_1UpdateUserDetailDto, List<MultipartFile> uploadFiles) {
		// 1) 회원 기본 정보 업데이트
		int result = admin101Mapper.updateAdmin101UserDetail(cryptoUtil.encrypt(admin101_1UpdateUserDetailDto));
		if (result == 0) {
			throw new RuntimeException("유저정보 업데이트 실패");
		}

		// 2) 수료증 파일 처리 (임시 → 실제 경로 이동 + file 메타 저장/삭제)
		EgovMap fileMap = new EgovMap();
		fileMap.put("path", CERTIFICATE_PATH); // 업로드 실제 저장 경로 (certificate/yyyy/MM/dd)
		fileMap.put("uploadFiles", uploadFiles); // multipart 업로드가 있을 경우 사용
		fileMap.put("attachedFiles", admin101_1UpdateUserDetailDto.getAttachedFiles()); // 청크 응답 메타
		fileMap.put("deleteAttachNos", admin101_1UpdateUserDetailDto.getDeleteAttachNos()); // 삭제 대상 file_oid 목록
		fileMap.put("tblNm", TABLE_USER); // file 연계용 테이블명
		fileMap.put("tblOid", CommonUtil.toLong(admin101_1UpdateUserDetailDto.getUserOid())); // user.user_oid
		fileMap.put("mdfcnId", SecurityUtil.getUser() != null ? SecurityUtil.getUser().getUserId() : null);
		fileMap.put("regId", SecurityUtil.getUser() != null ? SecurityUtil.getUser().getUserId() : null);

		try {
			fileService.processFiles(fileMap); // 파일 첨부해서 temp에 올려놓았던 파일을 실제 경로에 이동 및 메타 정규화
			fileService.saveFileMeta(fileMap); // file 메타 기록

			@SuppressWarnings("unchecked")
			List<Long> deleteAttachNos = (List<Long>) fileMap.get("deleteAttachNos");
			if (!CollectionUtils.isEmpty(deleteAttachNos)) {
				fileService.deleteFilesByFileNos(deleteAttachNos, SecurityUtil.getUser() != null ? SecurityUtil.getUser().getUserId() : null);
			}
		} catch (Exception e) {
			// 파일 처리 실패 시 전체 트랜잭션을 롤백시키기 위해 런타임 예외 전파
			throw new RuntimeException("수료증 파일 처리 중 오류가 발생했습니다.", e);
		}

		// 3) 최신 데이터 재조회 (마스킹/첨부 포함)
		Admin101_1ReqeustUserDetailDto userDetailDto = new Admin101_1ReqeustUserDetailDto();
		userDetailDto.setUserOid(admin101_1UpdateUserDetailDto.getUserOid());
		userDetailDto.setUserId(admin101_1UpdateUserDetailDto.getUserId());
		return selectAdmin101_1UserDetail(userDetailDto);
	}
}
