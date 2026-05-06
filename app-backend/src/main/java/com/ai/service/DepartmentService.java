package com.ai.service;

import com.ai.dto.DepartmentDTO;
import com.ai.entity.Department;

import java.util.List;

public interface DepartmentService {
    List<Department> findAll();
    Department findById(Long id);
    Department save(DepartmentDTO departmentDTO);
    void deleteById(Long id);
    Department update(DepartmentDTO departmentDTO);
    List<Department> findByParentId(Long parentId);
    List<Department> findAllWithChildren();
}
