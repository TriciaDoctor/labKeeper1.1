package com.lab.keeper.mapper;

import com.lab.keeper.entity.StockOut;
import com.lab.keeper.vo.StockOutVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface StockOutMapper {

    StockOutVO selectById(@Param("id") Long id);

    List<StockOutVO> selectList(@Param("consumableId") Long consumableId,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate,
                                @Param("department") String department,
                                @Param("receiver") String receiver);

    int insert(StockOut stockOut);

    int deleteById(@Param("id") Long id);

    List<Map<String, Object>> selectTopConsumed(@Param("limit") int limit);
}
