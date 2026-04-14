package com.lab.keeper.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class StockOutExcelVO {

    @ExcelProperty("出库单号")
    @ColumnWidth(18)
    private String outNo;

    @ExcelProperty("耗材名称")
    @ColumnWidth(20)
    private String consumableName;

    @ExcelProperty("耗材编码")
    @ColumnWidth(15)
    private String consumableCode;

    @ExcelProperty("规格")
    @ColumnWidth(15)
    private String specification;

    @ExcelProperty("数量")
    @ColumnWidth(10)
    private Integer quantity;

    @ExcelProperty("单位")
    @ColumnWidth(8)
    private String unit;

    @ExcelProperty("出库日期")
    @ColumnWidth(12)
    private String outDate;

    @ExcelProperty("用途")
    @ColumnWidth(20)
    private String usePurpose;

    @ExcelProperty("领用部门")
    @ColumnWidth(12)
    private String department;

    @ExcelProperty("领用人")
    @ColumnWidth(10)
    private String receiver;

    @ExcelProperty("操作人")
    @ColumnWidth(10)
    private String operatorName;
}
