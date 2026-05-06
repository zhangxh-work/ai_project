package com.ai.controller;

import com.ai.common.Result;
import com.ai.dto.DepartmentDTO;
import com.ai.entity.Department;
import com.ai.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "部门管理")
@RestController
@RequestMapping("/api/department")
public class DepartmentController {
    
    @Autowired
    private DepartmentService departmentService;

    @Operation(summary = "获取部门列表", description = "获取所有部门信息")
    @PreAuthorize("hasAuthority('system:department:list')")
    @GetMapping("/list")
    public Result list() {
        List<Department> departments = departmentService.findAll();
        return Result.success(departments);
    }

    @Operation(summary = "获取部门详情", description = "根据ID获取部门详细信息")
    @PreAuthorize("hasAuthority('system:department:query')")
    @GetMapping("/get/{id}")
    public Result get(@PathVariable Long id) {
        Department department = departmentService.findById(id);
        return Result.success(department);
    }

    @Operation(summary = "添加部门", description = "创建新的部门")
    @PreAuthorize("hasAuthority('system:department:add')")
    @PostMapping("/add")
    public Result add(@RequestBody DepartmentDTO departmentDTO) {
        Department department = departmentService.save(departmentDTO);
        return Result.success(department);
    }

    @Operation(summary = "编辑部门", description = "更新部门信息")
    @PreAuthorize("hasAuthority('system:department:edit')")
    @PutMapping("/edit")
    public Result edit(@RequestBody DepartmentDTO departmentDTO) {
        Department department = departmentService.update(departmentDTO);
        return Result.success(department);
    }

    @Operation(summary = "删除部门", description = "根据ID删除部门")
    @PreAuthorize("hasAuthority('system:department:delete')")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        departmentService.deleteById(id);
        return Result.success();
    }

    @Operation(summary = "获取部门树结构", description = "获取部门的树形结构数据")
    @PreAuthorize("hasAuthority('system:department:list')")
    @GetMapping("/tree")
    public Result tree() {
        List<Department> departments = departmentService.findAllWithChildren();
        return Result.success(departments);
    }

    @Operation(summary = "获取子部门列表", description = "根据父部门ID获取子部门列表")
    @PreAuthorize("hasAuthority('system:department:list')")
    @GetMapping("/children/{parentId}")
    public Result children(@PathVariable Long parentId) {
        List<Department> departments = departmentService.findByParentId(parentId);
        return Result.success(departments);
    }
}
