package com.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "登录日志实体")
@Data
@TableName("sys_login_log")
public class LoginLog {
    @Schema(description = "日志ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;
    
    @Schema(description = "用户名")
    @TableField("username")
    private String username;
    
    @Schema(description = "IP地址")
    @TableField("ip")
    private String ip;
    
    @Schema(description = "登录地点")
    @TableField("location")
    private String location;
    
    @Schema(description = "浏览器")
    @TableField("browser")
    private String browser;
    
    @Schema(description = "操作系统")
    @TableField("os")
    private String os;
    
    @Schema(description = "登录状态")
    @TableField("status")
    private String status;
    
    @Schema(description = "登录信息")
    @TableField("msg")
    private String msg;
    
    @Schema(description = "登录时间")
    @TableField("login_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime loginTime;
}