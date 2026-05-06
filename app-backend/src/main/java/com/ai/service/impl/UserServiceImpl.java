package com.ai.service.impl;

import com.ai.dto.*;
import com.ai.entity.User;
import com.ai.entity.Role;
import com.ai.mapper.UserMapper;
import com.ai.mapper.RoleMapper;
import com.ai.service.UserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Primary;

@Service
@Primary
@Transactional
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<User> findAll() {
        return userMapper.selectList(null);
    }

    @Override
    public User findById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User save(UserDTO userDTO) {
        // 校验 account 唯一性
        if (userDTO.getAccount() != null && !userDTO.getAccount().trim().isEmpty()) {
            if (userMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>().eq("account", userDTO.getAccount().trim()).eq("is_deleted", 0)) > 0) {
                throw new RuntimeException("账号已存在");
            }
        } else {
            throw new RuntimeException("账号不能为空");
        }
        
        // 校验 username 唯一性
        if (userDTO.getUsername() != null && !userDTO.getUsername().trim().isEmpty()) {
            if (userMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>().eq("username", userDTO.getUsername().trim()).eq("is_deleted", 0)) > 0) {
                throw new RuntimeException("用户名已存在");
            }
        } else {
            throw new RuntimeException("用户名不能为空");
        }
        
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        user.setAccount(userDTO.getAccount().trim());
        user.setUsername(userDTO.getUsername().trim());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setIsDeleted(0);
        
        // 关联角色
        if (userDTO.getRoleIds() != null && !userDTO.getRoleIds().isEmpty()) {
            List<Role> roles = roleMapper.selectBatchIds(userDTO.getRoleIds());
            user.setRoles(roles);
        }
        
        userMapper.insert(user);
        return user;
    }

    @Override
    public void deleteById(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setIsDeleted(1);
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
        }
    }

    @Override
    public User update(UserDTO userDTO) {
        User user = userMapper.selectById(userDTO.getId());
        if (user != null) {
            // 校验 account 唯一性（排除当前用户）
            if (userDTO.getAccount() != null && !userDTO.getAccount().trim().isEmpty()) {
                long count = userMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                        .eq("account", userDTO.getAccount().trim())
                        .ne("id", userDTO.getId())
                        .eq("is_deleted", 0));
                if (count > 0) {
                    throw new RuntimeException("账号已存在");
                }
                user.setAccount(userDTO.getAccount().trim());
            }
            
            // 校验 username 唯一性（排除当前用户）
            if (userDTO.getUsername() != null && !userDTO.getUsername().trim().isEmpty()) {
                long count = userMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                        .eq("username", userDTO.getUsername().trim())
                        .ne("id", userDTO.getId())
                        .eq("is_deleted", 0));
                if (count > 0) {
                    throw new RuntimeException("用户名已存在");
                }
                user.setUsername(userDTO.getUsername().trim());
            }
            
            BeanUtils.copyProperties(userDTO, user);
            user.setUpdateTime(LocalDateTime.now());
            
            // 关联角色
            if (userDTO.getRoleIds() != null && !userDTO.getRoleIds().isEmpty()) {
                List<Role> roles = roleMapper.selectBatchIds(userDTO.getRoleIds());
                user.setRoles(roles);
            }
            
            userMapper.updateById(user);
            return user;
        }
        return null;
    }

    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = userMapper.selectById(id);
        if (user != null) {
            if (passwordEncoder.matches(oldPassword, user.getPassword())) {
                user.setPassword(passwordEncoder.encode(newPassword));
                user.setUpdateTime(LocalDateTime.now());
                userMapper.updateById(user);
            } else {
                throw new RuntimeException("旧密码错误");
            }
        }
    }

    @Override
    public List<User> findByDeptId(Long deptId) {
        return userMapper.selectList(null).stream()
                .filter(user -> user.getDeptId() != null && user.getDeptId().equals(deptId))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByUsername(String username) {
        return userMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>().eq("username", username).eq("is_deleted", 0)) > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        return userMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>().eq("email", email).eq("is_deleted", 0)) > 0;
    }

    @Override
    public boolean existsByAccount(String account) {
        return userMapper.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>().eq("account", account).eq("is_deleted", 0)) > 0;
    }

    @Override
    public void updateProfile(UpdateProfileRequest request) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            currentUser.setUsername(request.getUsername());
            currentUser.setEmail(request.getEmail());
            currentUser.setPhone(request.getPhone());
            currentUser.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(currentUser);
        }
    }

    @Override
    public void changeCurrentUserPassword(ChangePasswordRequest request) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            if (passwordEncoder.matches(request.getOldPassword(), currentUser.getPassword())) {
                currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
                currentUser.setUpdateTime(LocalDateTime.now());
                userMapper.updateById(currentUser);
            } else {
                throw new RuntimeException("原密码错误");
            }
        }
    }

    @Override
    public PageList<User> findUsersByQuery(UserQuery query) {
        Page<User> page = new Page<>(query.getPageNum(), query.getPageSize());
        return new PageList<>(userMapper.selectUsersByQuery(page, query));
    }
    
    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            user = userMapper.findByAccount(username);
        }
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        // 加载用户角色信息
        user.setRoles(roleMapper.selectRolesByUserId(user.getId()));
        return user;
    }
}