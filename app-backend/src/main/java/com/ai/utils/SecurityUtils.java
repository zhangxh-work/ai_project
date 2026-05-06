package com.ai.utils;

import com.ai.entity.User;
import com.ai.entity.Role;
import com.ai.entity.Menu;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.stream.Collectors;

public class SecurityUtils {
    
    public static User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User) authentication.getPrincipal();
        }
        return null;
    }
    
    public static List<String> getCurrentUserPermissions() {
        User user = getCurrentUser();
        if (user != null) {
            return user.getRoles().stream()
                    .flatMap(role -> role.getMenus().stream())
                    .filter(menu -> menu.getPerms() != null && !menu.getPerms().isEmpty())
                    .map(Menu::getPerms)
                    .collect(Collectors.toList());
        }
        return null;
    }
    
    public static List<Role> getCurrentUserRoles() {
        User user = getCurrentUser();
        if (user != null) {
            return user.getRoles();
        }
        return null;
    }
    
    public static boolean hasPermission(String permission) {
        List<String> permissions = getCurrentUserPermissions();
        return permissions != null && permissions.contains(permission);
    }
    
    public static String getCurrentUserDataScope() {
        User user = getCurrentUser();
        if (user != null) {
            // 取用户角色中最大的数据权限范围
            String dataScope = "4"; // 默认仅本人数据权限
            for (Role role : user.getRoles()) {
                String roleDataScope = role.getDataScope();
                if (roleDataScope != null) {
                    // 1：全部数据权限 2：本部门及以下数据权限 3：本部门数据权限 4：仅本人数据权限
                    if (Integer.parseInt(roleDataScope) < Integer.parseInt(dataScope)) {
                        dataScope = roleDataScope;
                    }
                }
            }
            return dataScope;
        }
        return "4";
    }
    
    public static Long getCurrentUserDeptId() {
        User user = getCurrentUser();
        if (user != null) {
            return user.getDeptId();
        }
        return null;
    }
    
    public static Long getCurrentUserId() {
        User user = getCurrentUser();
        if (user != null) {
            return user.getId();
        }
        return null;
    }
}