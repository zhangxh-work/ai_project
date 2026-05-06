package com.ai.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "分页结果")
@Data
public class PageList<T> {
    @Schema(description = "总记录数")
    private Long total;
    @Schema(description = "数据列表")
    private List<T> rows;
    @Schema(description = "页码")
    private Long pageNum;
    @Schema(description = "每页大小")
    private Long pageSize;

    public PageList(IPage<T> page) {
        this.setRows(page.getRecords());
        this.total = page.getTotal();
        this.pageNum = page.getCurrent();
        this.pageSize = page.getSize();
    }
}
