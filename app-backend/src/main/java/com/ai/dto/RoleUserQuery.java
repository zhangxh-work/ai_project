package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "角色用户查询参数")
@Data
public class RoleUserQuery extends BaseQuery {
    @Schema(description = "角色ID")
    private Long roleId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "账号")
    private String account;
}