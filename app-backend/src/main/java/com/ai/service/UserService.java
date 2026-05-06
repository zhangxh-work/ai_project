package com.ai.service;

import com.ai.dto.*;
import com.ai.entity.User;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {
    List<User> findAll();
    User findById(Long id);
    User save(UserDTO userDTO);
    void deleteById(Long id);
    User update(UserDTO userDTO);
    void changePassword(Long id, String oldPassword, String newPassword);
    List<User> findByDeptId(Long deptId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByAccount(String account);
    void updateProfile(UpdateProfileRequest request);
    void changeCurrentUserPassword(ChangePasswordRequest request);
    PageList<User> findUsersByQuery(UserQuery query);
    User findByUsername(String username);
}