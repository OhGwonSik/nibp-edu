package egovframework.portal.org.service.impl;

import java.util.List;

import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import egovframework.common.exception.BusinessException;
import egovframework.common.exception.ErrorCode;
import egovframework.portal.org.domain.OrgDTO;
import egovframework.portal.org.mapper.OrgMapper;
import egovframework.portal.org.service.OrgService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrgServiceImpl extends EgovAbstractServiceImpl implements OrgService {

    private final OrgMapper orgMapper;

    @Override
    public PageInfo<OrgDTO> selectOrgList(OrgDTO filter) throws Exception {
        PageHelper.startPage(filter.getPage(), filter.getSize());

        List<OrgDTO> list = orgMapper.selectOrgList(filter);

        return new PageInfo<>(list);
    }

    @Override
    public void insertOrg(OrgDTO orgDTO) {
        String normalizedBiz = normalizeBrno(orgDTO.getBrno());
        orgDTO.setBrno(normalizedBiz);
        orgDTO.setUseYn("Y");
        orgMapper.insertOrg(orgDTO);
    }

    @Override
    public boolean isBizRegNoAvailable(String brno) {
        String normalizedBiz = normalizeBrno(brno);
        OrgDTO existingOrg = orgMapper.selectByBrno(normalizedBiz);
        return existingOrg == null;
    }

    private String normalizeBrno(String raw) {
        if (raw == null) return null;

        // 숫자만 추출
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() != 10) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST_FORMAT,
                    "사업자등록번호는 숫자 10자리여야 합니다."
            );
        }

        // ###-##-##### 포맷으로 변환
        return digits.substring(0, 3) + "-" +
                digits.substring(3, 5) + "-" +
                digits.substring(5);
    }
}
