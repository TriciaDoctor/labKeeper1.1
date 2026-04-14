package com.lab.keeper.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OperationLogExcelVO {

    @ExcelProperty("操作人")
    @ColumnWidth(12)
    private String username;

    @ExcelProperty("操作模块")
    @ColumnWidth(12)
    private String module;

    @ExcelProperty("操作动作")
    @ColumnWidth(15)
    private String action;

    @ExcelProperty("请求方法")
    @ColumnWidth(25)
    private String method;

    @ExcelProperty("操作IP")
    @ColumnWidth(15)
    private String ip;

    @ExcelProperty("操作状态")
    @ColumnWidth(10)
    private String statusText;

    @ExcelProperty("错误信息")
    @ColumnWidth(25)
    private String errorMsg;

    @ExcelProperty("耗时(ms)")
    @ColumnWidth(10)
    private Long costTime;

    @ExcelProperty("操作时间")
    @ColumnWidth(20)
    private String createTimeText;
}
