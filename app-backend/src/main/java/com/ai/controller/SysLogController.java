package com.ai.controller;

import com.ai.common.Result;
import com.ai.dto.PageList;
import com.ai.dto.SysLogQuery;
import com.ai.entity.SysLog;
import com.ai.service.SysLogService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SysLogController {

    @Autowired
    private SysLogService sysLogService;

    @Operation(summary = "获取系统日志列表", description = "获取所有系统日志记录")
    @PreAuthorize("hasAuthority('system:syslog:list')")
    @GetMapping("/syslog/list")
    public Result list() {
        List<SysLog> sysLogs = sysLogService.findAll();
        return Result.success(sysLogs);
    }

    @Operation(summary = "分页查询系统日志", description = "根据条件分页查询系统日志记录")
    @PreAuthorize("hasAuthority('system:syslog:list')")
    @GetMapping("/log/sys")
    public Result page(SysLogQuery query) {
        PageList<SysLog> pageData = sysLogService.findByPage(query);
        return Result.success(pageData);
    }

    @Operation(summary = "获取用户增长数据", description = "获取指定天数内的用户增长数据")
    @GetMapping("/syslog/user-growth")
    public Result getUserGrowth(@RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> growthData = sysLogService.getUserGrowthData(days);
        return Result.success(growthData);
    }

    @Operation(summary = "删除系统日志", description = "根据ID删除系统日志记录")
    @PreAuthorize("hasAuthority('system:syslog:delete')")
    @DeleteMapping("/syslog/delete/{id}")
    public Result delete(@PathVariable Long id) {
        sysLogService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "批量删除系统日志", description = "批量删除指定ID的系统日志记录")
    @PreAuthorize("hasAuthority('system:syslog:delete')")
    @DeleteMapping("/syslog/deleteAll")
    public Result deleteAll(@RequestBody List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            sysLogService.deleteBatchIds(ids);
        }
        return Result.success();
    }
}