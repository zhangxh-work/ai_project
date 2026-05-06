package com.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "系统日志实体")
@Data
@TableName("sys_log")
public class SysLog {
    @Schema(description = "日志ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;
    
    @Schema(description = "用户名")
    @TableField("username")
    private String username;
    
    @Schema(description = "操作")
    @TableField("operation")
    private String operation;
    
    @Schema(description = "方法")
    @TableField("method")
    private String method;
    
    @Schema(description = "参数")
    @TableField("params")
    private String params;
    
    @Schema(description = "IP地址")
    @TableField("ip")
    private String ip;
    
    @Schema(description = "执行时间")
    @TableField("time")
    private Long time;
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}