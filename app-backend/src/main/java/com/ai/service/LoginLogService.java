package com.ai.service;

import com.ai.dto.LoginLogQuery;
import com.ai.dto.PageList;
import com.ai.entity.LoginLog;

import java.util.List;

public interface LoginLogService {
    List<LoginLog> findAll();
    LoginLog save(LoginLog loginLog);
    void deleteById(Long id);
    void deleteAll();
    void deleteBatchIds(List<Long> ids);
    PageList<LoginLog> findByPage(LoginLogQuery query);
}