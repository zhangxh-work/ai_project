package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;

@Schema(description = "菜单DTO")
@Data
public class MenuDTO {
    @Schema(description = "菜单ID")
    private Long id;
    @Schema(description = "菜单名称")
    private String menuName;
    @Schema(description = "父菜单ID")
    private Long parentId;
    @Schema(description = "排序号")
    private Integer orderNum;
    @Schema(description = "路由路径")
    private String path;
    @Schema(description = "组件路径")
    private String component;
    @Schema(description = "路由参数")
    private String query;
    @Schema(description = "是否为外链")
    private Integer isFrame;
    @Schema(description = "是否缓存")
    private Integer isCache;
    @Schema(description = "菜单类型")
    private String menuType;
    @Schema(description = "是否可见")
    private String visible;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "权限标识")
    private String perms;
    @Schema(description = "菜单图标")
    private String icon;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    @Schema(description = "子菜单")
    private List<MenuDTO> children;
}