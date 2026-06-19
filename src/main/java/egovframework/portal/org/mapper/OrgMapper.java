package egovframework.portal.org.mapper;

import egovframework.portal.org.domain.OrgDTO;
import java.util.List;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

@Mapper
public interface OrgMapper {

    List<OrgDTO> selectOrgList(OrgDTO filter) throws Exception;

    OrgDTO selectByBrno(String brno);

    int insertOrg(OrgDTO orgDTO);
}
