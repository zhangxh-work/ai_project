package com.ai.config;

import com.ai.common.JwtUtil;
import com.ai.entity.Menu;
import com.ai.entity.Role;
import com.ai.entity.User;
import com.ai.mapper.RoleMapper;
import com.ai.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * JWT 认证过滤器
 * 从请求头中提取并验证 token，将认证结果设置到 SecurityContext 中
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    /**
     * 每次请求调用一次，提取并验证 JWT token
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                // 验证 token 并提取用户名
                if (jwtUtil.validateToken(token)) {
                    String username = jwtUtil.getUsernameFromToken(token);

                    // 根据用户名加载完整用户信息（含角色和菜单权限）
                    User user = loadUserWithPermissions(username);

                    if (user != null) {
                        // 将认证结果存入 SecurityContext
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                logger.error("JWT 令牌验证失败: " + e.getMessage());
            }
        }

        chain.doFilter(request, response);
    }

    /**
     * 根据用户名加载用户及其角色、菜单权限
     */
    private User loadUserWithPermissions(String username) {
        // 先通过用户名查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            user = userMapper.findByAccount(username);
        }
        if (user == null) {
            return null;
        }

        // 如果用户未启用或已删除，不赋予权限
        if (!user.isEnabled() || user.getIsDeleted() == 1) {
            return user;
        }

        // 加载用户角色
        List<Role> roles = roleMapper.selectRolesByUserId(user.getId());
        if (roles == null || roles.isEmpty()) {
            user.setRoles(Collections.emptyList());
            return user;
        }
        user.setRoles(roles);

        // 从角色的菜单中收集所有权限标识
        Set<String> perms = new HashSet<>();
        for (Role role : roles) {
            if (role.getRoleKey() != null && !role.getRoleKey().isEmpty()) {
                perms.add(role.getRoleKey());
            }
            List<Menu> menus = roleMapper.selectMenusByRoleId(role.getId());
            if (menus != null) {
                for (Menu menu : menus) {
                    if (menu.getPerms() != null && !menu.getPerms().trim().isEmpty()) {
                        perms.add(menu.getPerms());
                    }
                }
            }
        }

        // 将权限转换为 Spring Security 的 GrantedAuthority
        Collection<SimpleGrantedAuthority> authorities = perms.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        user.setAuthorities(authorities);

        return user;
    }
}
