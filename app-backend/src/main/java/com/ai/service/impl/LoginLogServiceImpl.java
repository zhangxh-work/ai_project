package com.ai.service.impl;

import com.ai.dto.LoginLogQuery;
import com.ai.dto.PageList;
import com.ai.entity.LoginLog;
import com.ai.mapper.LoginLogMapper;
import com.ai.service.LoginLogService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class LoginLogServiceImpl implements LoginLogService {

    @Autowired
    private LoginLogMapper loginLogMapper;

    @Override
    public List<LoginLog> findAll() {
        return loginLogMapper.selectList(null);
    }

    @Override
    public LoginLog save(LoginLog loginLog) {
        loginLogMapper.insert(loginLog);
        return loginLog;
    }

    @Override
    public void deleteById(Long id) {
        loginLogMapper.deleteById(id);
    }

    @Override
    public void deleteAll() {
        loginLogMapper.delete(new QueryWrapper<>());
    }

    @Override
    public void deleteBatchIds(List<Long> ids) {
        loginLogMapper.deleteBatchIds(ids);
    }

    @Override
    public PageList<LoginLog> findByPage(LoginLogQuery query) {
        Page<LoginLog> page = new Page<>(query.getPageNum(), query.getPageSize());
        QueryWrapper<LoginLog> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(query.getUsername())) {
            queryWrapper.like("username", query.getUsername());
        }
        if (StringUtils.hasText(query.getIp())) {
            queryWrapper.like("ip", query.getIp());
        }
        if (StringUtils.hasText(query.getStatus())) {
            queryWrapper.eq("status", query.getStatus());
        }
        if (StringUtils.hasText(query.getStartTime())) {
            queryWrapper.ge("login_time", query.getStartTime());
        }
        if (StringUtils.hasText(query.getEndTime())) {
            queryWrapper.le("login_time", query.getEndTime());
        }

        queryWrapper.orderByDesc("login_time");

        return new PageList<>(loginLogMapper.selectPage(page, queryWrapper));
    }
}