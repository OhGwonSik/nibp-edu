package egovframework.portal.org.service;

import com.github.pagehelper.PageInfo;
import egovframework.portal.org.domain.OrgDTO;

public interface OrgService {
    PageInfo<OrgDTO> selectOrgList(OrgDTO filter) throws Exception;

    void insertOrg(OrgDTO orgDTO);

    boolean isBizRegNoAvailable(String brno);
}
