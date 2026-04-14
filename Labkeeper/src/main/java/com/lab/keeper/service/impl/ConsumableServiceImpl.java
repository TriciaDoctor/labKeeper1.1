package com.lab.keeper.service.impl;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lab.keeper.common.exception.BusinessException;
import com.lab.keeper.common.result.PageResult;
import com.lab.keeper.dto.ConsumableDTO;
import com.lab.keeper.entity.Consumable;
import com.lab.keeper.mapper.ConsumableMapper;
import com.lab.keeper.service.ConsumableService;
import com.lab.keeper.vo.ConsumableExcelVO;
import com.lab.keeper.vo.ConsumableVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConsumableServiceImpl implements ConsumableService {

    private final ConsumableMapper consumableMapper;

    @Override
    public PageResult<ConsumableVO> listConsumables(String name, String code, Long categoryId,
                                                    Boolean stockWarning, int page, int size) {
        PageHelper.startPage(page, size);
        List<ConsumableVO> list = consumableMapper.selectList(name, code, categoryId, stockWarning);
        PageInfo<ConsumableVO> pageInfo = new PageInfo<>(list);
        list.forEach(vo -> vo.setStockWarning(vo.getCurrentStock() <= vo.getMinStock()));
        return PageResult.of(pageInfo.getTotal(), list);
    }

    @Override
    public ConsumableVO getById(Long id) {
        List<ConsumableVO> list = consumableMapper.selectList(null, null, null, null);
        return list.stream()
                .filter(v -> v.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new BusinessException(404, "耗材不存在"));
    }

    @Override
    public void addConsumable(ConsumableDTO dto) {
        if (consumableMapper.selectByCode(dto.getCode()) != null) {
            throw new BusinessException("耗材编码已存在");
        }
        Consumable consumable = new Consumable();
        fillEntity(consumable, dto);
        consumableMapper.insert(consumable);
    }

    @Override
    public void updateConsumable(ConsumableDTO dto) {
        Consumable existing = consumableMapper.selectById(dto.getId());
        if (existing == null) {
            throw new BusinessException(404, "耗材不存在");
        }
        Consumable codeCheck = consumableMapper.selectByCode(dto.getCode());
        if (codeCheck != null && !codeCheck.getId().equals(dto.getId())) {
            throw new BusinessException("耗材编码已被占用");
        }
        fillEntity(existing, dto);
        consumableMapper.update(existing);
    }

    @Override
    public void deleteConsumable(Long id) {
        if (consumableMapper.selectById(id) == null) {
            throw new BusinessException(404, "耗材不存在");
        }
        consumableMapper.deleteById(id);
    }

    private void fillEntity(Consumable consumable, ConsumableDTO dto) {
        consumable.setCode(dto.getCode());
        consumable.setName(dto.getName());
        consumable.setCategoryId(dto.getCategoryId());
        consumable.setSpecification(dto.getSpecification());
        consumable.setUnit(dto.getUnit());
        consumable.setBrand(dto.getBrand());
        consumable.setSupplier(dto.getSupplier());
        consumable.setMinStock(dto.getMinStock() != null ? dto.getMinStock() : 0);
        consumable.setPrice(dto.getPrice());
        consumable.setStorageLocation(dto.getStorageLocation());
        consumable.setRemark(dto.getRemark());
    }

    @Override
    public void exportConsumables(HttpServletResponse response, String name, String code,
                                   Long categoryId, Boolean stockWarning) throws IOException {
        List<ConsumableVO> list = consumableMapper.selectList(name, code, categoryId, stockWarning);
        List<ConsumableExcelVO> excelList = list.stream().map(vo -> {
            ConsumableExcelVO excel = new ConsumableExcelVO();
            excel.setCode(vo.getCode());
            excel.setName(vo.getName());
            excel.setCategoryName(vo.getCategoryName());
            excel.setSpecification(vo.getSpecification());
            excel.setUnit(vo.getUnit());
            excel.setBrand(vo.getBrand());
            excel.setSupplier(vo.getSupplier());
            excel.setCurrentStock(vo.getCurrentStock());
            excel.setMinStock(vo.getMinStock());
            excel.setPrice(vo.getPrice());
            excel.setStorageLocation(vo.getStorageLocation());
            return excel;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("耗材列表", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ConsumableExcelVO.class)
                .sheet("耗材列表")
                .doWrite(excelList);
    }
}
