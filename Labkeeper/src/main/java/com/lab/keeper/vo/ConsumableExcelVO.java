package com.lab.keeper.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ConsumableExcelVO {

    @ExcelProperty("耗材编码")
    @ColumnWidth(15)
    private String code;

    @ExcelProperty("耗材名称")
    @ColumnWidth(20)
    private String name;

    @ExcelProperty("分类")
    @ColumnWidth(15)
    private String categoryName;

    @ExcelProperty("规格型号")
    @ColumnWidth(15)
    private String specification;

    @ExcelProperty("单位")
    @ColumnWidth(10)
    private String unit;

    @ExcelProperty("品牌")
    @ColumnWidth(15)
    private String brand;

    @ExcelProperty("供应商")
    @ColumnWidth(20)
    private String supplier;

    @ExcelProperty("当前库存")
    @ColumnWidth(12)
    private Integer currentStock;

    @ExcelProperty("最低库存")
    @ColumnWidth(12)
    private Integer minStock;

    @ExcelProperty("单价")
    @ColumnWidth(10)
    private BigDecimal price;

    @ExcelProperty("存放位置")
    @ColumnWidth(15)
    private String storageLocation;
}
