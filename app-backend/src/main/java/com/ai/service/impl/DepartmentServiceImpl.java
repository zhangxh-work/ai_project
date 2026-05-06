package com.ai.service.impl;

import com.ai.dto.DepartmentDTO;
import com.ai.entity.Department;
import com.ai.mapper.DepartmentMapper;
import com.ai.service.DepartmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DepartmentServiceImpl implements DepartmentService {
    
    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public List<Department> findAll() {
        return departmentMapper.selectList(null);
    }

    @Override
    public Department findById(Long id) {
        return departmentMapper.selectById(id);
    }

    @Override
    public Department save(DepartmentDTO departmentDTO) {
        Department department = new Department();
        BeanUtils.copyProperties(departmentDTO, department);
        department.setCreateTime(LocalDateTime.now());
        department.setUpdateTime(LocalDateTime.now());
        department.setIsDeleted(0);
        departmentMapper.insert(department);
        return department;
    }

    @Override
    public void deleteById(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department != null) {
            department.setIsDeleted(1);
            department.setUpdateTime(LocalDateTime.now());
            departmentMapper.updateById(department);
        }
    }

    @Override
    public Department update(DepartmentDTO departmentDTO) {
        Department department = departmentMapper.selectById(departmentDTO.getId());
        if (department != null) {
            BeanUtils.copyProperties(departmentDTO, department);
            department.setUpdateTime(LocalDateTime.now());
            departmentMapper.updateById(department);
            return department;
        }
        return null;
    }

    @Override
    public List<Department> findByParentId(Long parentId) {
        return departmentMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Department>().eq("parent_id", parentId).eq("is_deleted", 0));
    }

    @Override
    public List<Department> findAllWithChildren() {
        List<Department> departments = departmentMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Department>().eq("parent_id", 0L).eq("is_deleted", 0));
        for (Department department : departments) {
            buildDepartmentTree(department);
        }
        return departments;
    }

    private void buildDepartmentTree(Department department) {
        List<Department> children = departmentMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Department>().eq("parent_id", department.getId()).eq("is_deleted", 0));
        if (!children.isEmpty()) {
            department.setChildren(children);
            for (Department child : children) {
                buildDepartmentTree(child);
            }
        }
    }
}