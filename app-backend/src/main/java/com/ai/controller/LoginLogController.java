package com.ai.controller;

import com.ai.common.Result;
import com.ai.dto.LoginLogQuery;
import com.ai.dto.PageList;
import com.ai.entity.LoginLog;
import com.ai.service.LoginLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "登录日志管理")
@RestController
@RequestMapping("/api")
public class LoginLogController {

    @Autowired
    private LoginLogService loginLogService;

    @Operation(summary = "获取登录日志列表", description = "获取所有登录日志记录")
    @PreAuthorize("hasAuthority('system:loginlog:list')")
    @GetMapping("/loginlog/list")
    public Result list() {
        List<LoginLog> loginLogs = loginLogService.findAll();
        return Result.success(loginLogs);
    }

    @Operation(summary = "分页查询登录日志", description = "根据条件分页查询登录日志记录")
    @PreAuthorize("hasAuthority('system:loginlog:list')")
    @GetMapping("/log/login")
    public Result page(LoginLogQuery query) {
        PageList<LoginLog> pageData = loginLogService.findByPage(query);
        return Result.success(pageData);
    }

    @Operation(summary = "删除登录日志", description = "根据ID删除登录日志记录")
    @PreAuthorize("hasAuthority('system:loginlog:delete')")
    @DeleteMapping("/loginlog/delete/{id}")
    public Result delete(@PathVariable Long id) {
        loginLogService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "批量删除登录日志", description = "批量删除指定ID的登录日志记录")
    @PreAuthorize("hasAuthority('system:loginlog:delete')")
    @DeleteMapping("/loginlog/deleteAll")
    public Result deleteAll(@RequestBody List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            loginLogService.deleteBatchIds(ids);
        }
        return Result.success();
    }
}