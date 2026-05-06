package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "部门查询参数")
@Data
public class DepartmentQuery extends BaseQuery {
    @Schema(description = "部门名称")
    private String deptName;
    @Schema(description = "负责人")
    private String leader;
}
