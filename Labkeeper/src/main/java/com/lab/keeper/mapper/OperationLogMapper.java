package com.lab.keeper.mapper;

import com.lab.keeper.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface OperationLogMapper {

    int insert(OperationLog log);

    List<OperationLog> selectList(@Param("username") String username,
                                  @Param("module") String module,
                                  @Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate);
}
