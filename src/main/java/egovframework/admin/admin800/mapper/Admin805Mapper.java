package egovframework.admin.admin800.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.admin.admin800.domain.Admin805VO;
import egovframework.admin.admin800.domain.Admin805filterDto;

@Mapper
public interface Admin805Mapper {
	List<Admin805VO> selectPermissionChangeLogWithFilter(Admin805filterDto filter);
}
