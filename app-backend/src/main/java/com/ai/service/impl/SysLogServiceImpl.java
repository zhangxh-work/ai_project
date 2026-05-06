package com.ai.service.impl;

import com.ai.dto.PageList;
import com.ai.dto.SysLogQuery;
import com.ai.entity.SysLog;
import com.ai.mapper.SysLogMapper;
import com.ai.service.SysLogService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class SysLogServiceImpl implements SysLogService {

    @Autowired
    private SysLogMapper sysLogMapper;

    @Override
    public List<SysLog> findAll() {
        return sysLogMapper.selectList(null);
    }

    @Override
    public SysLog save(SysLog sysLog) {
        sysLogMapper.insert(sysLog);
        return sysLog;
    }

    @Override
    public void deleteById(Long id) {
        sysLogMapper.deleteById(id);
    }

    @Override
    public void deleteAll() {
        sysLogMapper.delete(new QueryWrapper<>());
    }

    @Override
    public void deleteBatchIds(List<Long> ids) {
        sysLogMapper.deleteBatchIds(ids);
    }

    @Override
    public PageList<SysLog> findByPage(SysLogQuery query) {
        Page<SysLog> page = new Page<>(query.getPageNum(), query.getPageSize());
        QueryWrapper<SysLog> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(query.getUsername())) {
            queryWrapper.like("username", query.getUsername());
        }
        if (StringUtils.hasText(query.getOperation())) {
            queryWrapper.like("operation", query.getOperation());
        }
        if (StringUtils.hasText(query.getStartTime())) {
            queryWrapper.ge("create_time", query.getStartTime());
        }
        if (StringUtils.hasText(query.getEndTime())) {
            queryWrapper.le("create_time", query.getEndTime());
        }

        queryWrapper.orderByDesc("create_time");

        return new PageList<>(sysLogMapper.selectPage(page, queryWrapper));
    }

    @Override
    public List<Map<String, Object>> getUserGrowthData(Integer days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.format(formatter));
            dayData.put("count", 0);
            result.add(dayData);
        }

        QueryWrapper<SysLog> queryWrapper = new QueryWrapper<>();
        LocalDateTime startDate = today.minusDays(days).atStartOfDay();
        queryWrapper.ge("create_time", startDate);
        queryWrapper.le("create_time", today.plusDays(1).atStartOfDay());
        List<SysLog> logs = sysLogMapper.selectList(queryWrapper);

        Map<String, Long> countMap = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getCreateTime().toLocalDate().format(formatter),
                        Collectors.counting()
                ));

        for (Map<String, Object> dayData : result) {
            String dateStr = (String) dayData.get("date");
            if (countMap.containsKey(dateStr)) {
                dayData.put("count", countMap.get(dateStr));
            }
        }

        return result;
    }
}