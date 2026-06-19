package egovframework.portal.code.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import egovframework.portal.code.domain.CodeResponseDTO;
import egovframework.portal.code.mapper.CodeMapper;
import egovframework.portal.code.service.CodeService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CodeServiceImpl extends EgovAbstractServiceImpl implements CodeService {

    private final CodeMapper codeMapper;

    @Override
    public List<CodeResponseDTO> getCodeList(Integer grpCdOid) {
        return codeMapper.selectCodeListByGrpCdOid(grpCdOid);
    }

    @Override
    public List<CodeResponseDTO> getCodeListByGrpCd(String grpCd) {
        return codeMapper.selectGroupCodeListByGrpCd(grpCd);
    }

    @Override
    public List<CodeResponseDTO> selectBoardTypeList() {
        String grpCd = "BOARD_TYPE";
        return codeMapper.selectGroupCodeListByGrpCd(grpCd);
    }
}
