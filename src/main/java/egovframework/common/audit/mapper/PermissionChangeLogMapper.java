package egovframework.common.audit.mapper;

import java.util.List;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.common.audit.domain.PermissionChangeLog;

@Mapper
public interface PermissionChangeLogMapper {
    /**
     * 권한 변경 로그 저장
     * @param log 권한 변경 로그 객체
     * @return
     */
    int insertPermissionChangeLog(List<PermissionChangeLog> log);
}
