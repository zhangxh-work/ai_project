package com.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "角色实体")
@Data
@TableName("sys_role")
public class Role {
    @Schema(description = "角色ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @Schema(description = "角色名称")
    @TableField("role_name")
    private String roleName;
    
    @Schema(description = "角色标识")
    @TableField("role_key")
    private String roleKey;
    
    @Schema(description = "角色排序")
    @TableField("role_sort")
    private Integer roleSort;
    
    @Schema(description = "数据范围")
    @TableField("data_scope")
    private String dataScope;
    
    @Schema(description = "状态")
    @TableField("status")
    private String status;
    
    @Schema(description = "是否删除")
    @TableField("is_deleted")
    private Integer isDeleted;
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    // 角色菜单关系
    @JsonIgnore
    @TableField(exist = false)
    private List<Menu> menus;
    
    // 角色用户关系
    @JsonIgnore
    @TableField(exist = false)
    private List<User> users;
}