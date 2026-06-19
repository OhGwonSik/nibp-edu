package egovframework.portal.user.service.impl;

import egovframework.common.auth.domain.BaseUser;
import egovframework.common.auth.mapper.AuthMapper;
import egovframework.common.component.AESComponent;
import egovframework.common.constant.Constants;
import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.common.file.service.FileService;
import egovframework.common.file.service.FileUploadService;
import egovframework.common.util.CryptoUtil;
import egovframework.common.util.SecurityUtil;
import egovframework.portal.lecture.domain.UserCertificateDto;
import egovframework.portal.user.dto.User;
import egovframework.portal.user.dto.UserDTO;
import egovframework.portal.user.mapper.UserMapper;
import egovframework.portal.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends EgovAbstractServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final FileUploadService fileUploadService;
    private final FileService fileService;
    private final CryptoUtil cryptoUtil;
    private final PasswordEncoder passwordEncoder;
    private final AESComponent aesComponent;
    private final AuthMapper authMapper;

    @Override
    public Long signup(UserDTO dto, MultipartFile certificateFile) throws IOException {
        // upsertUser를 공용으로 쓰고, 여기서는 신규만 들어오기 때문에 insert 결과 userOid만 리턴
        upsertUser(dto, certificateFile);
        return dto.getUserOid();
    }

    @Override
    public boolean upsertUser(UserDTO dto, MultipartFile certificateFile) throws IOException {
        // 이메일 중복체크
        if (!isEmailAvailable(dto)) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }
        // 핸드폰번호 중복체크
        if (!isPhoneAvailable(dto)) {
            throw new BusinessException(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        User vo = dto.convertToVO();

        log.info("회원 파일 업로드 테스트 서비스 UserVo =================> {}", vo);
        log.info("회원 파일 업로드 테스트 서비스 certificateFile =================> {}", certificateFile);

        int result;

        if (dto.getUserOid() == null) {
            // 아이디 필수
            if (dto.getUserId() == null || dto.getUserId().isBlank()) {
                throw new BusinessException(ErrorCode.REQUIRED_FIELD_MISSING, "아이디는 필수입니다.");
            }
            // 아이디 형식 (6~10자, 영문 또는 영문/숫자 조합)
            if (!dto.getUserId().matches("^(?=.*[A-Za-z])[A-Za-z0-9]{6,10}$")) {
                throw new BusinessException(ErrorCode.VALIDATION_FAILED, "아이디는 6~10자의 영문 또는 영문/숫자 조합이어야 합니다.");
            }
            // 비밀번호 필수
            if (dto.getPswd() == null || dto.getPswd().isBlank()) {
                throw new BusinessException(ErrorCode.REQUIRED_FIELD_MISSING, "비밀번호는 필수입니다.");
            }
            // 비밀번호 복잡도 (8자 이상, 대문자/소문자/숫자/특수문자 중 3가지 이상)
            if (!isValidPassword(dto.getPswd())) {
                throw new BusinessException(ErrorCode.VALIDATION_FAILED, "비밀번호는 8자 이상이며, 영문 대문자/소문자/숫자/특수문자 중 3가지 이상을 포함해야 합니다.");
            }
            // 비밀번호 암호화
            vo.setPswd(passwordEncoder.encode(dto.getPswd()));
            User encVo = cryptoUtil.encrypt(vo);

            result = userMapper.insertUser(encVo);
            dto.setUserOid(encVo.getUserOid());
        } else {
            // 수정: 비밀번호 입력한 경우에만 변경
            if (dto.getPswd() != null && !dto.getPswd().isBlank()) {
                vo.setPswd(passwordEncoder.encode(dto.getPswd()));
            }
            User encVo = cryptoUtil.encrypt(vo);

            result = userMapper.updateUser(encVo);
        }

        Long userOid = dto.getUserOid();

        // 파일 업로드 있는 경우 처리
        if (certificateFile != null && !certificateFile.isEmpty()) {
            EgovMap egovMap = new EgovMap();
            egovMap.put("path", "certificate");
            egovMap.put("uploadFiles", List.of(certificateFile));   // 업로드 공통 코드를 파일 여러개 업로드 하는 거 기준으로 만들어 놓아서 이렇게 했음
            BaseUser currentUser = SecurityUtil.getUser();
            String userId = (currentUser != null) ? currentUser.getUserId() : (dto.getUserId() != null ? dto.getUserId() : Constants.SYSTEM_ID);
            egovMap.put("regId", userId);
            egovMap.put("mdfcnId", userId);

            // 파일 업로드
            fileService.processFiles(egovMap);

            // 파일에 대한 정보 DB에 저장
            egovMap.put("tblNm", "user");    // 어떤 테이블의 파일인지
            egovMap.put("tblOid", userOid);         // 어떤 테이블의 어떤 pk의 파일인지
            fileService.saveFileMeta(egovMap);
        }

        return result > 0;
    }

    @Override
    @Transactional
    public EgovMap saveUserCertificate(Long userOid, MultipartFile file) throws IOException {
        EgovMap egovMap = new EgovMap();
        egovMap.put("path", "certificate");
        egovMap.put("uploadFiles", List.of(file));

        String userId = Objects.requireNonNull(SecurityUtil.getUser()).getUserId();
        egovMap.put("regId", userId);
        egovMap.put("mdfcnId", userId);

        // 파일 업로드
        fileService.processFiles(egovMap);

        // 파일에 대한 정보 DB에 저장
        egovMap.put("tblNm", "user");    // 어떤 테이블의 파일인지
        egovMap.put("tblOid", userOid);         // 어떤 테이블의 어떤 pk의 파일인지
        fileService.saveFileMeta(egovMap);

        return egovMap;
    }

    @Override
    public boolean existsCertificateByUserOid(Long userOid) {
        if (userOid == null) {
            return false;
        }
        return userMapper.existsCertificateByUserOid(userOid);
    }

    @Override
    public int countUserIdForInsert(EgovMap map) {
        String idKey = "userId";
        map.setValue(map.indexOf(idKey), cryptoUtil.encrypt(map.get(idKey)));
        return userMapper.countUserIdForInsert(map);
    }

    @Override
    public int countUserEmail(EgovMap map) {
        return userMapper.countUserEmail(map);
    }


    @Override
    public boolean isUserIdAvailable(String userId) {
        EgovMap param = new EgovMap();
        param.put("userId", userId);

        int count = countUserIdForInsert(param);
        return count == 0;   // true = 사용 가능, false = 중복
    }

    @Override
    public boolean isEmailAvailable(UserDTO userDTO) {
            EgovMap map = new EgovMap();

            User vo = new User();
            vo.setEmlLcal(userDTO.getEmlLcal());

            User encryptedVo = cryptoUtil.encrypt(vo);
            String encryptedLocal = encryptedVo.getEmlLcal();

            map.put("emlLcal", encryptedLocal);          // 암호문
            map.put("emlDmn",   userDTO.getEmlDmn());     // 도메인은 평문

            // 수정 화면에서 “자기 자신은 제외”하고 싶으면 옵션으로 추가
            if (userDTO.getUserOid() != null) {
                map.put("userOid", userDTO.getUserOid());
            }

            int count = userMapper.countUserEmail(map);
            return count == 0;
    }

    @Override
    public boolean isPhoneAvailable(UserDTO userDTO) {
        EgovMap map = new EgovMap();

        User vo = new User();
        vo.setMpnoPfx(userDTO.getMpnoPfx());
        vo.setMpnoMid(userDTO.getMpnoMid());
        vo.setMpnoSfx(userDTO.getMpnoSfx());

        User encryptedVo = cryptoUtil.encrypt(vo);

        map.put("mpnoPfx", encryptedVo.getMpnoPfx());
        map.put("mpnoMid", encryptedVo.getMpnoMid());
        map.put("mpnoSfx", encryptedVo.getMpnoSfx());

        // 수정 화면에서 "자기 자신은 제외"하고 싶으면 옵션으로 추가
        if (userDTO.getUserOid() != null) {
            map.put("userOid", userDTO.getUserOid());
        }

        int count = userMapper.countUserPhone(map);
        return count == 0;
    }

    private boolean isValidPassword(String pswd) {
        if (pswd == null || pswd.length() < 8) return false;
        int types = 0;
        if (pswd.matches(".*[A-Z].*")) types++;
        if (pswd.matches(".*[a-z].*")) types++;
        if (pswd.matches(".*[0-9].*")) types++;
        if (pswd.matches(".*[^A-Za-z0-9].*")) types++;
        return types >= 3;
    }

    @Override
    public BaseUser selectUserByUserOidDecrypted(Long userOid) {
        String key = aesComponent.getSecretKey();
        return authMapper.selectUserByUserOid (userOid, key);
    }

    @Override
    public UserCertificateDto selectCertificateByUserOid(Long userOid) {
        return userMapper.selectCertificateByUserOid(userOid);
    }

    @Override
    public int updatePswd(UserDTO userDTO, BaseUser principal) {
        if (principal == null) {
            throw new RuntimeException("인증된 사용자 정보를 찾을 수 없습니다.");
        }
        
        // 본인인증 정보 검증
        if (userDTO.getVerifyName() == null || userDTO.getVerifyBirth() == null || userDTO.getVerifyMobileNo() == null) {
            throw new RuntimeException("본인인증이 필요합니다.");
        }
        
        // DB에서 사용자 정보 조회 (복호화된 상태)
        String key = aesComponent.getSecretKey();
        BaseUser authUser = authMapper.selectUserByUserId(principal.getUserId(), key);
        
        if (authUser == null) {
            throw new RuntimeException("사용자 정보를 찾을 수 없습니다.");
        }
        
        // 본인인증 정보와 DB 정보 비교
        String dbName = authUser.getUserNmKorn();
        String dbBirth = authUser.getBrdt();
        String dbMobileNo = authUser.getMpnoPfx() + authUser.getMpnoMid() + authUser.getMpnoSfx();
        
        String verifyMobileNo = userDTO.getVerifyMobileNo().replaceAll("[^0-9]", "");

        if (!dbName.equals(userDTO.getVerifyName())
                || !dbBirth.equals(userDTO.getVerifyBirth())
                || !dbMobileNo.equals(verifyMobileNo)) {

            throw new RuntimeException("본인인증 정보가 회원정보와 일치하지 않습니다.");
        }
        
        // 현재 비밀번호 확인
        if (!passwordEncoder.matches(userDTO.getCurrentPswd(), authUser.getPswd())) {
            throw new RuntimeException("현재 비밀번호가 일치하지 않습니다.");
        }
        
        // 새 비밀번호가 현재 비밀번호와 같은지 확인
        if (passwordEncoder.matches(userDTO.getNewPswd(), authUser.getPswd())) {
            throw new RuntimeException("현재 비밀번호와 같습니다.");
        }
        
        // 새 비밀번호와 확인 비밀번호 일치 여부
        if (!userDTO.getNewPswd().equals(userDTO.getNewPwdConfirm())) {
            throw new RuntimeException("새 비밀번호가 일치하지 않습니다.");
        }

        userDTO.setUserOid(principal.getUserOid());
        userDTO.setMdfcnId(principal.getUserId());
        userDTO.setMdfcnDt(LocalDateTime.now());
        userDTO.setNewPswd(passwordEncoder.encode(userDTO.getNewPswd()));

        Integer result = userMapper.updatePswd(userDTO);

        if (result == 0) {
            throw new RuntimeException("비밀번호 수정에 실패했습니다.");
        }

        return result;
    }

    @Override
    public int withdrawUser(UserDTO userDTO, BaseUser principal) {
        if (principal == null) {
            throw new RuntimeException("인증된 사용자 정보를 찾을 수 없습니다.");
        }
        String key = aesComponent.getSecretKey();
        BaseUser authUser = authMapper.selectUserByUserId(principal.getUserId(),key);

        if ("ADMIN".equalsIgnoreCase(authUser.getUserAuthrt())) {
            throw new RuntimeException("관리자 계정은 탈퇴할 수 없습니다.");
        }

        if (authUser != null && !passwordEncoder.matches(userDTO.getCurrentPswd(), authUser.getPswd())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }

        // 1. 탈퇴 시퀀스 생성 (del00000001, del00000002, ...)
        String delToken = userMapper.getNextWithdrawSeq();
        log.info("[WITHDRAW] Generated delToken: {} for userOid: {}", delToken, principal.getUserOid());

        // 2. 더미 비밀번호 생성 (bcrypt 해시)
        String dummyPassword = "$2a$10$dummyHashForWithdrawnUser0000000000000000000000000000";

        // 3. DTO에 설정
        userDTO.setUserOid(principal.getUserOid());
        userDTO.setDelToken(delToken);
        userDTO.setDummyPassword(dummyPassword);
        userDTO.setMdfcnId(principal.getUserId());
        userDTO.setMdfcnDt(LocalDateTime.now());

        // 4. 탈퇴 처리
        int result = userMapper.withdrawUser(userDTO);

        if (result > 0) {
            log.info("[WITHDRAW] Successfully withdrew user. userOid: {}, delToken: {}", 
                    principal.getUserOid(), delToken);
        }

        return result;
    }

    @Override
    @Transactional
    public void deleteUserCertificate(Long userOid, String mdfcnId) {
        if (userOid == null) {
            throw new RuntimeException("인증된 사용자 정보를 찾을 수 없습니다.");
        }

        // 1) 수료증 존재 여부 확인
        UserCertificateDto cert = userMapper.selectCertificateByUserOid(userOid);
        if (cert == null) {
            throw new RuntimeException("삭제할 수료증이 존재하지 않습니다.");
        }

        String path   = (String) cert.getStrgFilePath();
        String name   = (String) cert.getStrgFileNm();

        // 2) 물리 파일 삭제
        try {
            fileUploadService.deleteStoredFile(path, name);
        } catch (IOException e) {
            log.warn("수료증 파일 삭제 실패 path={}, name={}", path, name, e);
            throw new RuntimeException("수료증 파일 삭제 중 오류가 발생했습니다.");
        }

        // 3) file 논리 삭제 (use_yn = 'N')
        fileService.deleteFilesByTable("user", userOid, mdfcnId);

    }
}