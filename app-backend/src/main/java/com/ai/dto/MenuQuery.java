package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "菜单查询参数")
@Data
public class MenuQuery extends BaseQuery {
    @Schema(description = "菜单名称")
    private String menuName;
    @Schema(description = "路由路径")
    private String path;
}
