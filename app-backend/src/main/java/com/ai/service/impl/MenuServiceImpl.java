package com.ai.service.impl;

import com.ai.dto.MenuDTO;
import com.ai.entity.Menu;
import com.ai.entity.Role;
import com.ai.mapper.MenuMapper;
import com.ai.mapper.RoleMapper;
import com.ai.service.MenuService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class MenuServiceImpl implements MenuService {
    
    @Autowired
    private MenuMapper menuMapper;
    
    @Autowired
    private RoleMapper roleMapper;

    @Override
    public List<Menu> findAll() {
        return menuMapper.selectList(null);
    }

    @Override
    public Menu findById(Long id) {
        return menuMapper.selectById(id);
    }

    @Override
    public Menu save(MenuDTO menuDTO) {
        Menu menu = new Menu();
        BeanUtils.copyProperties(menuDTO, menu);
        menu.setCreateTime(LocalDateTime.now());
        menu.setUpdateTime(LocalDateTime.now());
        menuMapper.insert(menu);
        return menu;
    }

    @Override
    public void deleteById(Long id) {
        menuMapper.deleteById(id);
    }

    @Override
    public Menu update(MenuDTO menuDTO) {
        Menu menu = menuMapper.selectById(menuDTO.getId());
        if (menu != null) {
            BeanUtils.copyProperties(menuDTO, menu);
            menu.setUpdateTime(LocalDateTime.now());
            menuMapper.updateById(menu);
            return menu;
        }
        return null;
    }

    @Override
    public List<Menu> findByParentId(Long parentId) {
        return menuMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Menu>().eq("parent_id", parentId));
    }

    @Override
    public List<Menu> findAllWithChildren() {
        List<Menu> menus = menuMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Menu>().eq("parent_id", 0L));
        for (Menu menu : menus) {
            buildMenuTree(menu);
        }
        return menus;
    }

    @Override
    public List<Menu> findByMenuTypeIn(List<String> menuTypes) {
        return menuMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Menu>().in("menu_type", menuTypes));
    }

    @Override
    public List<Menu> findMenusByRoleId(Long roleId) {
        return roleMapper.selectMenusByRoleId(roleId);
    }

    @Override
    public List<Long> findAllMenuIds() {
        List<Menu> menus = menuMapper.selectList(null);
        return menus.stream().map(Menu::getId).collect(Collectors.toList());
    }

    @Override
    public List<Menu> getRoleMenuTree(Long roleId) {
        // 获取所有菜单
        List<Menu> allMenus = menuMapper.selectList(null);

        // 构建完整的菜单树
        Map<Long, Menu> menuMap = new HashMap<>();
        List<Menu> rootMenus = new ArrayList<>();

        for (Menu menu : allMenus) {
            // 创建新的 Menu 对象，避免修改原始数据
            Menu menuCopy = new Menu();
            BeanUtils.copyProperties(menu, menuCopy);
            menuCopy.setChildren(new ArrayList<>());

            menuMap.put(menuCopy.getId(), menuCopy);

            if (menu.getParentId() == null || menu.getParentId() == 0) {
                rootMenus.add(menuCopy);
            }
        }

        // 构建父子关系
        for (Menu menu : allMenus) {
            if (menu.getParentId() != null && menu.getParentId() != 0) {
                Menu parent = menuMap.get(menu.getParentId());
                if (parent != null) {
                    Menu child = menuMap.get(menu.getId());
                    if (child != null) {
                        parent.getChildren().add(child);
                    }
                }
            }
        }

        // 按 orderNum 排序
        sortMenuTree(rootMenus);

        return rootMenus;
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        List<Menu> roleMenus = findMenusByRoleId(roleId);
        if (roleMenus == null || roleMenus.isEmpty()) {
            return new ArrayList<>();
        }
        return roleMenus.stream()
            .map(Menu::getId)
            .collect(Collectors.toList());
    }

    private void sortMenuTree(List<Menu> menus) {
        if (menus == null || menus.isEmpty()) {
            return;
        }
        menus.sort(Comparator.comparing(Menu::getOrderNum));
        for (Menu menu : menus) {
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                sortMenuTree(menu.getChildren());
            }
        }
    }

    private void buildMenuTree(Menu menu) {
        List<Menu> children = menuMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Menu>().eq("parent_id", menu.getId()));
        if (!children.isEmpty()) {
            menu.setChildren(children);
            for (Menu child : children) {
                buildMenuTree(child);
            }
        }
    }
}