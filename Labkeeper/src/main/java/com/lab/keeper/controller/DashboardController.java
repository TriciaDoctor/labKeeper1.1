package com.lab.keeper.controller;

import com.lab.keeper.common.result.Result;
import com.lab.keeper.mapper.ConsumableMapper;
import com.lab.keeper.mapper.StockInMapper;
import com.lab.keeper.mapper.StockOutMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final StockOutMapper stockOutMapper;
    private final StockInMapper stockInMapper;

    @GetMapping("/top-consumed")
    public Result<List<Map<String, Object>>> topConsumed() {
        List<Map<String, Object>> list = stockOutMapper.selectTopConsumed(10);
        return Result.success(list);
    }

    @GetMapping("/expiring-items")
    public Result<List<Map<String, Object>>> expiringItems() {
        List<Map<String, Object>> list = stockInMapper.selectExpiringItems(30);
        return Result.success(list);
    }
}
