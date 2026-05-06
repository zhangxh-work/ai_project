package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Schema(description = "修改密码请求")
@Data
public class ChangePasswordRequest {
    
    @Schema(description = "用户ID")
    private Long id;
    
    @Schema(description = "原密码")
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;
    
    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
