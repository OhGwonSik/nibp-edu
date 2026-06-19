package egovframework.portal.edudata.service;

import com.github.pagehelper.PageInfo;
import egovframework.portal.edudata.dto.EduDataFilter;
import egovframework.portal.edudata.dto.EdudataDTO;

public interface EdudataService {
    PageInfo<?> selectEduDataPostListWithFilter(EduDataFilter filter);
    EdudataDTO selectEdudataDetail(Long edudataNo);
}