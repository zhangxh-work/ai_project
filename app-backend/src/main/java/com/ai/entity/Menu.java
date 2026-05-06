package com.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "菜单实体")
@Data
@TableName("sys_menu")
public class Menu {
    @Schema(description = "菜单ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @Schema(description = "菜单名称")
    @TableField("menu_name")
    private String menuName;
    
    @Schema(description = "父菜单ID")
    @TableField("parent_id")
    private Long parentId;
    
    @Schema(description = "排序号")
    @TableField("order_num")
    private Integer orderNum;
    
    @Schema(description = "路由路径")
    @TableField("path")
    private String path;
    
    @Schema(description = "组件路径")
    @TableField("component")
    private String component;
    
    @Schema(description = "路由参数")
    @TableField("query")
    private String query;
    
    @Schema(description = "是否为外链")
    @TableField("is_frame")
    private Integer isFrame;
    
    @Schema(description = "是否缓存")
    @TableField("is_cache")
    private Integer isCache;
    
    @Schema(description = "菜单类型")
    @TableField("menu_type")
    private String menuType;
    
    @Schema(description = "是否可见")
    @TableField("visible")
    private String visible;
    
    @Schema(description = "状态")
    @TableField("status")
    private String status;
    
    @Schema(description = "权限标识")
    @TableField("perms")
    private String perms;
    
    @Schema(description = "菜单图标")
    @TableField("icon")
    private String icon;
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    // 子菜单
    @TableField(exist = false)
    private List<Menu> children;
}