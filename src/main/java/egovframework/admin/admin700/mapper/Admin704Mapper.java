package egovframework.admin.admin700.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.admin.admin700.domain.Admin704SearchDTO;
import egovframework.admin.admin700.domain.Admin704VO;

@Mapper
public interface Admin704Mapper {
    List<Admin704VO> selectAdmin704List(Admin704SearchDTO params);
}
