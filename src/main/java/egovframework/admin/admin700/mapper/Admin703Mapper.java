package egovframework.admin.admin700.mapper;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;
import org.egovframe.rte.psl.dataaccess.util.EgovMap;

import egovframework.admin.admin700.domain.Admin703VO;

import java.util.List;

@Mapper
public interface Admin703Mapper {
	public List<Admin703VO> selectAdmin703List(EgovMap egovMap);
}
