package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "角色查询参数")
@Data
public class RoleQuery extends BaseQuery {
    @Schema(description = "角色名称")
    private String roleName;
    @Schema(description = "角色标识")
    private String roleKey;
}
