package com.ai.controller;

import com.ai.common.Result;
import com.ai.dto.MenuDTO;
import com.ai.entity.Menu;
import com.ai.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "菜单管理")
@RestController
@RequestMapping("/api/menu")
public class MenuController {
    
    @Autowired
    private MenuService menuService;

    @Operation(summary = "获取菜单列表", description = "获取所有菜单信息")
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/list")
    public Result list() {
        List<Menu> menus = menuService.findAll();
        return Result.success(menus);
    }

    @Operation(summary = "获取菜单详情", description = "根据ID获取菜单详细信息")
    @PreAuthorize("hasAuthority('system:menu:query')")
    @GetMapping("/get/{id}")
    public Result get(@PathVariable Long id) {
        Menu menu = menuService.findById(id);
        return Result.success(menu);
    }

    @Operation(summary = "添加菜单", description = "创建新的菜单")
    @PreAuthorize("hasAuthority('system:menu:add')")
    @PostMapping("/add")
    public Result add(@RequestBody MenuDTO menuDTO) {
        Menu menu = menuService.save(menuDTO);
        return Result.success(menu);
    }

    @Operation(summary = "编辑菜单", description = "更新菜单信息")
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @PutMapping("/edit")
    public Result edit(@RequestBody MenuDTO menuDTO) {
        Menu menu = menuService.update(menuDTO);
        return Result.success(menu);
    }

    @Operation(summary = "删除菜单", description = "根据ID删除菜单")
    @PreAuthorize("hasAuthority('system:menu:delete')")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        menuService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "获取菜单树结构", description = "获取菜单的树形结构数据")
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/tree")
    public Result tree() {
        List<Menu> menus = menuService.findAllWithChildren();
        return Result.success(menus);
    }

    @Operation(summary = "获取子菜单列表", description = "根据父菜单ID获取子菜单列表")
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/children/{parentId}")
    public Result children(@PathVariable Long parentId) {
        List<Menu> menus = menuService.findByParentId(parentId);
        return Result.success(menus);
    }

    @Operation(summary = "根据角色获取菜单", description = "根据角色ID获取该角色拥有的菜单")
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/byRole/{roleId}")
    public Result byRole(@PathVariable Long roleId) {
        List<Menu> menus = menuService.findMenusByRoleId(roleId);
        return Result.success(menus);
    }

    @Operation(summary = "获取角色菜单树", description = "获取角色的菜单树结构及已授权的菜单ID列表")
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/roleTree/{roleId}")
    public Result roleMenuTree(@PathVariable Long roleId) {
        List<Menu> menus = menuService.getRoleMenuTree(roleId);
        List<Long> permittedIds = menuService.getRoleMenuIds(roleId);

        Map<String, Object> result = new HashMap<>();
        result.put("menuTree", menus);
        result.put("permittedIds", permittedIds);

        return Result.success(result);
    }
}
