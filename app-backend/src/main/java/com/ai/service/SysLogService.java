package com.ai.service;

import com.ai.dto.PageList;
import com.ai.dto.SysLogQuery;
import com.ai.entity.SysLog;

import java.util.List;
import java.util.Map;

public interface SysLogService {
    List<SysLog> findAll();

    SysLog save(SysLog sysLog);

    void deleteById(Long id);

    void deleteAll();

    void deleteBatchIds(List<Long> ids);

    PageList<SysLog> findByPage(SysLogQuery query);

    List<Map<String, Object>> getUserGrowthData(Integer days);
}