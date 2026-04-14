package com.lab.keeper.common.task;

import com.lab.keeper.mapper.StockInMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExpiryCheckTask {

    private final StockInMapper stockInMapper;

    @Scheduled(cron = "0 0 8 * * ?")
    public void checkExpiringItems() {
        List<Map<String, Object>> expiringItems = stockInMapper.selectExpiringItems(30);
        if (!expiringItems.isEmpty()) {
            log.warn("=== 有效期预警 ===");
            for (Map<String, Object> item : expiringItems) {
                log.warn("耗材: {}, 批次: {}, 有效期: {}, 剩余天数: {}",
                        item.get("consumableName"),
                        item.get("batchNo"),
                        item.get("expireDate"),
                        item.get("daysLeft"));
            }
            log.warn("共 {} 条耗材即将过期，请及时处理！", expiringItems.size());
        } else {
            log.info("有效期检查完成，暂无即将过期耗材。");
        }
    }
}
