package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户查询参数")
@Data
public class UserQuery extends BaseQuery {
    @Schema(description = "账号")
    private String account;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "电话")
    private String phone;
    @Schema(description = "是否启用")
    private Boolean enabled;
    @Schema(description = "角色ID，用于查询未分配给指定角色的用户")
    private Long roleId;
}