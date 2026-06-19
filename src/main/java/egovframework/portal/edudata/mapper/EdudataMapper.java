package egovframework.portal.edudata.mapper;

import egovframework.portal.edudata.dto.EduDataFilter;
import egovframework.portal.edudata.dto.EdudataDTO;
import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import java.util.List;

@Mapper("edudataMapper")
public interface EdudataMapper {
    List<EdudataDTO> selectEduDataPostListWithFilter(EduDataFilter filter);
    EdudataDTO selectEduDataById(Long eduDataOid);
    EdudataDTO selectEduDataPrevNotice(Long eduDataOid);
    EdudataDTO selectEduDataNextNotice(Long eduDataOid);
}
