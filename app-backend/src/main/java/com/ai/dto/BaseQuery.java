package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "基础查询参数")
@Data
public class BaseQuery {
    @Schema(description = "页码，默认1")
    private Integer pageNum = 1;
    @Schema(description = "每页大小，默认10")
    private Integer pageSize = 10;
}
