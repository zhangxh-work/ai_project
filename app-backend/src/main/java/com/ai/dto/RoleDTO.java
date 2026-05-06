package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;

@Schema(description = "角色DTO")
@Data
public class RoleDTO {
    @Schema(description = "角色ID")
    private Long id;
    @Schema(description = "角色名称")
    private String roleName;
    @Schema(description = "角色标识")
    private String roleKey;
    @Schema(description = "角色排序")
    private Integer roleSort;
    @Schema(description = "数据范围")
    private String dataScope;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    @Schema(description = "菜单ID列表")
    private List<Long> menuIds;
}