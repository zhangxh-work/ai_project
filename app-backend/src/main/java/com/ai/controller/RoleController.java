package com.ai.controller;

import com.ai.common.Result;
import com.ai.dto.RoleDTO;
import com.ai.dto.RoleUserQuery;
import com.ai.entity.Role;
import com.ai.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/api/role")
public class RoleController {
    
    @Autowired
    private RoleService roleService;

    @Operation(summary = "获取角色列表", description = "获取所有角色信息")
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/list")
    public Result list() {
        List<Role> roles = roleService.findAll();
        return Result.success(roles);
    }

    @Operation(summary = "获取角色详情", description = "根据ID获取角色详细信息")
    @PreAuthorize("hasAuthority('system:role:query')")
    @GetMapping("/get/{id}")
    public Result get(@PathVariable Long id) {
        Role role = roleService.findById(id);
        return Result.success(role);
    }

    @Operation(summary = "添加角色", description = "创建新的角色")
    @PreAuthorize("hasAuthority('system:role:add')")
    @PostMapping("/add")
    public Result add(@RequestBody RoleDTO roleDTO) {
        Role role = roleService.save(roleDTO);
        return Result.success(role);
    }

    @Operation(summary = "编辑角色", description = "更新角色信息")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping("/edit")
    public Result edit(@RequestBody RoleDTO roleDTO) {
        Role role = roleService.update(roleDTO);
        return Result.success(role);
    }

    @Operation(summary = "删除角色", description = "根据ID删除角色")
    @PreAuthorize("hasAuthority('system:role:delete')")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        roleService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "获取所有角色", description = "获取所有角色信息（用于下拉选择）")
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/all")
    public Result all() {
        List<Role> roles = roleService.findAll();
        return Result.success(roles);
    }

    @Operation(summary = "更新角色菜单", description = "更新角色的菜单权限")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping("/updateMenus/{roleId}")
    public Result updateMenus(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        roleService.updateRoleMenus(roleId, menuIds);
        return Result.success();
    }

    @Operation(summary = "获取角色用户列表", description = "分页获取角色下的用户列表")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @GetMapping("/users/{roleId}")
    public Result getRoleUsers(@PathVariable Long roleId, 
                             @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum, 
                             @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(roleService.getRoleUsers(roleId, pageNum, pageSize));
    }

    @Operation(summary = "为角色添加用户", description = "批量为角色添加用户")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PostMapping("/addUsers/{roleId}")
    public Result addUsersToRole(@PathVariable Long roleId, @RequestBody List<Long> userIds) {
        roleService.addUsersToRole(roleId, userIds);
        return Result.success();
    }

    @Operation(summary = "从角色移除用户", description = "从角色中移除指定用户")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @DeleteMapping("/removeUser/{roleId}/{userId}")
    public Result removeUserFromRole(@PathVariable Long roleId, @PathVariable Long userId) {
        roleService.removeUserFromRole(roleId, userId);
        return Result.success();
    }

    @Operation(summary = "获取可选用户列表", description = "获取可以添加到角色的用户列表")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @GetMapping("/availableUsers/{roleId}")
    public Result getAvailableUsers(RoleUserQuery query) {
        return Result.success(roleService.getAvailableUsers(query));
    }
}