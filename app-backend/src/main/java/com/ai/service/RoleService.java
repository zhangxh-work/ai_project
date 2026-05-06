package com.ai.service;

import com.ai.dto.PageList;
import com.ai.dto.RoleDTO;
import com.ai.dto.RoleUserQuery;
import com.ai.entity.Role;
import com.ai.entity.User;

import java.util.List;

public interface RoleService {
    List<Role> findAll();
    Role findById(Long id);
    Role save(RoleDTO roleDTO);
    void deleteById(Long id);
    Role update(RoleDTO roleDTO);
    void updateRoleMenus(Long roleId, List<Long> menuIds);
    PageList<User> getRoleUsers(Long roleId, Integer pageNum, Integer pageSize);
    void addUsersToRole(Long roleId, List<Long> userIds);
    void removeUserFromRole(Long roleId, Long userId);
    PageList<User> getAvailableUsers(RoleUserQuery query);
}