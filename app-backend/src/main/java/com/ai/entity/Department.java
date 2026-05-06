package com.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "部门实体")
@Data
@TableName("sys_department")
public class Department {
    @Schema(description = "部门ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @Schema(description = "部门名称")
    @TableField("dept_name")
    private String deptName;
    
    @Schema(description = "父部门ID")
    @TableField("parent_id")
    private Long parentId;
    
    @Schema(description = "排序号")
    @TableField("order_num")
    private Integer orderNum;
    
    @Schema(description = "创建时间")
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @Schema(description = "更新时间")
    @TableField("update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    @Schema(description = "是否删除")
    @TableField("is_deleted")
    private Integer isDeleted;
    
    // 子部门
    @TableField(exist = false)
    private List<Department> children;
}