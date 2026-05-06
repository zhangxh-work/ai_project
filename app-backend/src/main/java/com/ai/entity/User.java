package com.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;

@Schema(description = "用户实体")
@Data
@TableName("sys_user")
public class User implements UserDetails {
    @Schema(description = "用户ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @Schema(description = "用户名")
    @TableField("username")
    private String username;
    
    @Schema(description = "账号")
    @TableField("account")
    private String account;
    
    @Schema(description = "邮箱")
    @TableField("email")
    private String email;
    
    @Schema(description = "密码")
    @TableField("password")
    private String password;
    
    @Schema(description = "是否启用")
    @TableField("enabled")
    private boolean enabled;
    
    @Schema(description = "昵称")
    @TableField("nick_name")
    private String nickName;
    
    @Schema(description = "电话")
    @TableField("phone")
    private String phone;
    
    @Schema(description = "部门ID")
    @TableField("dept_id")
    private Long deptId;
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    @Schema(description = "是否删除")
    @TableField("is_deleted")
    private Integer isDeleted;
    
    // 部门关系
    @JsonIgnore
    @TableField(exist = false)
    private Department department;
    
    // 角色关系
    @JsonIgnore
    @TableField(exist = false)
    private List<Role> roles;

    // 权限信息（内存中动态加载，不持久化）
    @JsonIgnore
    @TableField(exist = false)
    private Collection<? extends GrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (authorities == null || authorities.isEmpty()) {
            return Collections.emptyList();
        }
        return authorities;
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}