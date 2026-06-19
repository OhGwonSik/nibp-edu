package egovframework.portal.user.service;

import egovframework.common.auth.domain.BaseUser;
import egovframework.portal.lecture.domain.UserCertificateDto;
import egovframework.portal.user.dto.UserDTO;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UserService {
    Long signup(UserDTO dto , MultipartFile certificateFile) throws IOException;

    boolean upsertUser(UserDTO dto , MultipartFile certificateFile) throws IOException;

    boolean existsCertificateByUserOid(Long userOid);

    UserCertificateDto selectCertificateByUserOid(Long userOid);

    EgovMap saveUserCertificate(Long userOid, MultipartFile file) throws IOException;

    int countUserIdForInsert(EgovMap map);

    boolean isUserIdAvailable(String userId);

    int countUserEmail(EgovMap map);

    boolean isEmailAvailable(UserDTO userDTO);

    boolean isPhoneAvailable(UserDTO userDTO);

    BaseUser selectUserByUserOidDecrypted(Long userOid);

    int updatePswd(UserDTO userDTO, @Param("principal") BaseUser principal);

    int withdrawUser(UserDTO dto, BaseUser principal);

    void deleteUserCertificate(Long userOid, String userId);
}