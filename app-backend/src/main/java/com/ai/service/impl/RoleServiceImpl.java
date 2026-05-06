package com.ai.service.impl;

import com.ai.dto.PageList;
import com.ai.dto.RoleDTO;
import com.ai.dto.RoleUserQuery;
import com.ai.entity.Role;
import com.ai.entity.Menu;
import com.ai.entity.User;
import com.ai.mapper.RoleMapper;
import com.ai.mapper.MenuMapper;
import com.ai.mapper.UserMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ai.service.RoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private MenuMapper menuMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<Role> findAll() {
        return roleMapper.selectList(null);
    }

    @Override
    public Role findById(Long id) {
        return roleMapper.selectById(id);
    }

    @Override
    public Role save(RoleDTO roleDTO) {
        Role role = new Role();
        BeanUtils.copyProperties(roleDTO, role);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        role.setIsDeleted(0);
        
        // 关联菜单
        if (roleDTO.getMenuIds() != null && !roleDTO.getMenuIds().isEmpty()) {
            List<Menu> menus = menuMapper.selectBatchIds(roleDTO.getMenuIds());
            role.setMenus(menus);
        }
        
        roleMapper.insert(role);
        return role;
    }

    @Override
    public void deleteById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role != null) {
            role.setIsDeleted(1);
            role.setUpdateTime(LocalDateTime.now());
            roleMapper.updateById(role);
        }
    }

    @Override
    public Role update(RoleDTO roleDTO) {
        Role role = roleMapper.selectById(roleDTO.getId());
        if (role != null) {
            BeanUtils.copyProperties(roleDTO, role);
            role.setUpdateTime(LocalDateTime.now());
            
            // 关联菜单
            if (roleDTO.getMenuIds() != null && !roleDTO.getMenuIds().isEmpty()) {
                List<Menu> menus = menuMapper.selectBatchIds(roleDTO.getMenuIds());
                role.setMenus(menus);
            }
            
            roleMapper.updateById(role);
            return role;
        }
        return null;
    }

    @Override
    public void updateRoleMenus(Long roleId, List<Long> menuIds) {
        Role role = roleMapper.selectById(roleId);
        if (role != null) {
            List<Menu> menus = menuMapper.selectBatchIds(menuIds);
            role.setMenus(menus);
            role.setUpdateTime(LocalDateTime.now());
            roleMapper.updateById(role);
        }
    }

    @Override
    public PageList<User> getRoleUsers(Long roleId, Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        return new PageList<>(roleMapper.selectRoleUsers(page, roleId));
    }

    @Override
    public void addUsersToRole(Long roleId, List<Long> userIds) {
        for (Long userId : userIds) {
            roleMapper.insertUserRole(roleId, userId);
        }
    }

    @Override
    public void removeUserFromRole(Long roleId, Long userId) {
        roleMapper.deleteUserRole(roleId, userId);
    }

    @Override
    public PageList<User> getAvailableUsers(RoleUserQuery query) {
        Page<User> page = new Page<>(query.getPageNum(), query.getPageSize());
        return new PageList<>(roleMapper.selectAvailableUsers(page, query.getRoleId(), query.getUsername(), query.getAccount()));
    }

}