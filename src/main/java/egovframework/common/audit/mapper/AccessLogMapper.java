package egovframework.common.audit.mapper;

import org.egovframe.rte.psl.dataaccess.mapper.Mapper;

import egovframework.common.audit.domain.ApiAccessLog;

@Mapper
public interface AccessLogMapper {
    /**
     * 접근 로그 저장 (API, 페이지)
     * @param apiAccessLog
     * @return
     */
    int insertAccessLog(ApiAccessLog apiAccessLog);
}
