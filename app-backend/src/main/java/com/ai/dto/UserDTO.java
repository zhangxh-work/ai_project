package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;

@Schema(description = "用户DTO")
@Data
public class UserDTO {
    @Schema(description = "用户ID")
    private Long id;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "账号")
    private String account;
    @Schema(description = "昵称")
    private String nickName;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "电话")
    private String phone;
    @Schema(description = "密码")
    private String password;
    @Schema(description = "部门ID")
    private Long deptId;
    @Schema(description = "是否启用")
    private boolean enabled;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    @Schema(description = "角色ID列表")
    private List<Long> roleIds;
}