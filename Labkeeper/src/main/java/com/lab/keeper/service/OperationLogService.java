package com.lab.keeper.service;

import com.lab.keeper.common.result.PageResult;
import com.lab.keeper.entity.OperationLog;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

public interface OperationLogService {

    PageResult<OperationLog> listLogs(String username, String module,
                                       LocalDate startDate, LocalDate endDate,
                                       int page, int size);

    void saveLog(OperationLog log);

    void exportLogs(HttpServletResponse response, String username, String module,
                    LocalDate startDate, LocalDate endDate) throws IOException;
}
