package com.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;

@Schema(description = "部门DTO")
@Data
public class DepartmentDTO {
    @Schema(description = "部门ID")
    private Long id;
    @Schema(description = "部门名称")
    private String deptName;
    @Schema(description = "父部门ID")
    private Long parentId;
    @Schema(description = "排序号")
    private Integer orderNum;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    @Schema(description = "子部门")
    private List<DepartmentDTO> children;
}