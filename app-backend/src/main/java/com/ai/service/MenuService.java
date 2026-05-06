package com.ai.service;

import com.ai.dto.MenuDTO;
import com.ai.entity.Menu;

import java.util.List;

public interface MenuService {
    List<Menu> findAll();
    Menu findById(Long id);
    Menu save(MenuDTO menuDTO);
    void deleteById(Long id);
    Menu update(MenuDTO menuDTO);
    List<Menu> findByParentId(Long parentId);
    List<Menu> findAllWithChildren();
    List<Menu> findByMenuTypeIn(List<String> menuTypes);
    List<Menu> findMenusByRoleId(Long roleId);
    List<Long> findAllMenuIds();
    List<Menu> getRoleMenuTree(Long roleId);
    List<Long> getRoleMenuIds(Long roleId);
}
