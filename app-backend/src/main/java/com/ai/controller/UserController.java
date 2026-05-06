package com.ai.controller;

import com.ai.common.Result;
import com.ai.dto.ChangePasswordRequest;
import com.ai.dto.UpdateProfileRequest;
import com.ai.dto.UserDTO;
import com.ai.dto.UserQuery;
import com.ai.entity.User;
import com.ai.service.UserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final String ONLINE_USER_KEY_PREFIX = "online:user:";

    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Operation(summary = "查询用户列表")
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/list")
    public Result list(UserQuery query) {
        return Result.success(userService.findUsersByQuery(query));
    }

    @Operation(summary = "根据ID查询用户")
    @PreAuthorize("hasAuthority('system:user:query')")
    @GetMapping("/get/{id}")
    public Result get(@Parameter(description = "用户ID") @PathVariable Long id) {
        User user = userService.findById(id);
        return Result.success(user);
    }

    @Operation(summary = "新增用户")
    @PreAuthorize("hasAuthority('system:user:add')")
    @PostMapping("/add")
    public Result add(@RequestBody UserDTO userDTO) {
        User user = userService.save(userDTO);
        return Result.success(user);
    }

    @Operation(summary = "修改用户")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping("/edit")
    public Result edit(@RequestBody UserDTO userDTO) {
        User user = userService.update(userDTO);
        return Result.success(user);
    }

    @Operation(summary = "删除用户")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @DeleteMapping("/delete/{id}")
    public Result delete(@Parameter(description = "用户ID") @PathVariable Long id) {
        userService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "修改密码")
    @PreAuthorize("hasAuthority('system:user:resetPwd')")
    @PostMapping("/changePassword")
    public Result changePassword(@RequestBody ChangePasswordRequest request) {
        userService.changePassword(request.getId(), request.getOldPassword(), request.getNewPassword());
        return Result.success();
    }

    @Operation(summary = "根据部门查询用户")
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/byDept/{deptId}")
    public Result getByDept(@Parameter(description = "部门ID") @PathVariable Long deptId) {
        List<User> users = userService.findByDeptId(deptId);
        return Result.success(users);
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/profile")
    public Result getProfile() {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null && !(authentication.getPrincipal() instanceof String)) {
            User currentUser = (User) authentication.getPrincipal();
            return Result.success(currentUser);
        } else {
            return Result.error(401, "未登录或登录已过期");
        }
    }

    @Operation(summary = "检查账号是否存在")
    @GetMapping("/exist/account")
    public Result checkAccountExists(@Parameter(description = "账号") @RequestParam String account) {
        boolean exists = userService.existsByAccount(account);
        return Result.success(exists);
    }

    @Operation(summary = "获取在线用户数量")
    @GetMapping("/online-count")
    public Result getOnlineCount() {
        Set<String> keys = redisTemplate.keys(ONLINE_USER_KEY_PREFIX + "*");
        long count = keys != null ? keys.size() : 0;
        return Result.success(count);
    }

    @Operation(summary = "更新个人资料")
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public Result updateProfile(@RequestBody UpdateProfileRequest request) {
        userService.updateProfile(request);
        return Result.success();
    }
}
