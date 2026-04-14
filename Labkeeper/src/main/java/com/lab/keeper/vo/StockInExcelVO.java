package com.lab.keeper.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockInExcelVO {

    @ExcelProperty("入库单号")
    @ColumnWidth(18)
    private String inNo;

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

    @ExcelProperty("单价")
    @ColumnWidth(10)
    private BigDecimal price;

    @ExcelProperty("总金额")
    @ColumnWidth(12)
    private BigDecimal totalAmount;

    @ExcelProperty("供应商")
    @ColumnWidth(20)
    private String supplier;

    @ExcelProperty("入库日期")
    @ColumnWidth(12)
    private String inDate;

    @ExcelProperty("有效期")
    @ColumnWidth(12)
    private String expireDate;

    @ExcelProperty("批次号")
    @ColumnWidth(15)
    private String batchNo;

    @ExcelProperty("操作人")
    @ColumnWidth(10)
    private String operatorName;
}
