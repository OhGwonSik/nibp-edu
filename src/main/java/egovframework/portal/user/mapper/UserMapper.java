package egovframework.portal.user.mapper;

import egovframework.portal.lecture.domain.UserCertificateDto;
import egovframework.portal.user.dto.User;
import egovframework.portal.user.dto.UserDTO;
import org.apache.ibatis.annotations.Param;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

@Mapper
public interface UserMapper {
    int insertUser(User vo);

    int updateUser(User vo);

    void insertUserCertificate(UserCertificateDto dto);

    boolean existsCertificateByUserOid(Long userOid);

    int countUserIdForInsert(EgovMap map);

    int countUserIdForUpdate(EgovMap egovMap);

    int countUserEmail(EgovMap map);

    int countUserPhone(EgovMap map);

    int countUserByIdentity(EgovMap map);

    User selectUserByUserOidDecrypted(@Param("userOid") Long userOid, @Param("aesKey") String aesKey);

    UserCertificateDto selectCertificateByUserOid(@Param("userOid") Long userOid);

    int updatePswd(UserDTO userDTO);

    String getNextWithdrawSeq();

    int withdrawUser(UserDTO userDTO);
}
