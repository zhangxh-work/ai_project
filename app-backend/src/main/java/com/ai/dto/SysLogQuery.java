package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "系统日志查询参数")
@EqualsAndHashCode(callSuper = true)
@Data
public class SysLogQuery extends BaseQuery {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "操作")
    private String operation;
    @Schema(description = "开始时间")
    private String startTime;
    @Schema(description = "结束时间")
    private String endTime;
}
