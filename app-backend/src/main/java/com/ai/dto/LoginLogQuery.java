package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "登录日志查询参数")
@EqualsAndHashCode(callSuper = true)
@Data
public class LoginLogQuery extends BaseQuery {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "IP地址")
    private String ip;
    @Schema(description = "登录状态")
    private String status;
    @Schema(description = "开始时间")
    private String startTime;
    @Schema(description = "结束时间")
    private String endTime;
}
