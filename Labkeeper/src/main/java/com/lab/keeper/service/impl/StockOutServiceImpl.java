package com.lab.keeper.service.impl;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lab.keeper.common.exception.BusinessException;
import com.lab.keeper.common.result.PageResult;
import com.lab.keeper.dto.StockOutDTO;
import com.lab.keeper.entity.Consumable;
import com.lab.keeper.entity.StockOut;
import com.lab.keeper.mapper.ConsumableMapper;
import com.lab.keeper.mapper.StockOutMapper;
import com.lab.keeper.service.StockOutService;
import com.lab.keeper.util.NoGenerator;
import com.lab.keeper.vo.StockOutExcelVO;
import com.lab.keeper.vo.StockOutVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockOutServiceImpl implements StockOutService {

    private final StockOutMapper stockOutMapper;
    private final ConsumableMapper consumableMapper;

    @Override
    public PageResult<StockOutVO> listStockOut(Long consumableId, LocalDate startDate, LocalDate endDate,
                                               String department, String receiver, int page, int size) {
        PageHelper.startPage(page, size);
        List<StockOutVO> list = stockOutMapper.selectList(consumableId, startDate, endDate, department, receiver);
        PageInfo<StockOutVO> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), list);
    }

    @Override
    public StockOutVO getById(Long id) {
        StockOutVO vo = stockOutMapper.selectById(id);
        if (vo == null) {
            throw new BusinessException(404, "出库记录不存在");
        }
        return vo;
    }

    @Override
    @Transactional
    public void addStockOut(StockOutDTO dto, Long operatorId) {
        Consumable consumable = consumableMapper.selectById(dto.getConsumableId());
        if (consumable == null) {
            throw new BusinessException(404, "耗材不存在");
        }
        if (consumable.getCurrentStock() < dto.getQuantity()) {
            throw new BusinessException("库存不足，当前库存: " + consumable.getCurrentStock());
        }

        StockOut stockOut = new StockOut();
        stockOut.setOutNo(NoGenerator.generateOutNo());
        stockOut.setConsumableId(dto.getConsumableId());
        stockOut.setQuantity(dto.getQuantity());
        stockOut.setOutDate(dto.getOutDate());
        stockOut.setUsePurpose(dto.getUsePurpose());
        stockOut.setDepartment(dto.getDepartment());
        stockOut.setReceiver(dto.getReceiver());
        stockOut.setOperatorId(operatorId);
        stockOut.setRemark(dto.getRemark());
        stockOutMapper.insert(stockOut);

        // 扣减库存（传负数）
        consumableMapper.updateStock(dto.getConsumableId(), -dto.getQuantity());
    }

    @Override
    @Transactional
    public void deleteStockOut(Long id, Long operatorId) {
        StockOutVO vo = stockOutMapper.selectById(id);
        if (vo == null) {
            throw new BusinessException(404, "出库记录不存在");
        }
        stockOutMapper.deleteById(id);
        // 回滚库存
        consumableMapper.updateStock(vo.getConsumableId(), vo.getQuantity());
    }

    @Override
    public void exportStockOut(HttpServletResponse response, Long consumableId, LocalDate startDate,
                                LocalDate endDate, String department, String receiver) throws IOException {
        List<StockOutVO> list = stockOutMapper.selectList(consumableId, startDate, endDate, department, receiver);
        List<StockOutExcelVO> excelList = list.stream().map(vo -> {
            StockOutExcelVO excel = new StockOutExcelVO();
            excel.setOutNo(vo.getOutNo());
            excel.setConsumableName(vo.getConsumableName());
            excel.setConsumableCode(vo.getConsumableCode());
            excel.setSpecification(vo.getSpecification());
            excel.setQuantity(vo.getQuantity());
            excel.setUnit(vo.getUnit());
            excel.setOutDate(vo.getOutDate() != null ? vo.getOutDate().toString() : "");
            excel.setUsePurpose(vo.getUsePurpose());
            excel.setDepartment(vo.getDepartment());
            excel.setReceiver(vo.getReceiver());
            excel.setOperatorName(vo.getOperatorName());
            return excel;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("出库记录", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), StockOutExcelVO.class)
                .sheet("出库记录")
                .doWrite(excelList);
    }
}
