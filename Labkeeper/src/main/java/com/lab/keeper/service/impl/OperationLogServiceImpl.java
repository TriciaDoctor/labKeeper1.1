package com.lab.keeper.service.impl;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.lab.keeper.common.result.PageResult;
import com.lab.keeper.entity.OperationLog;
import com.lab.keeper.mapper.OperationLogMapper;
import com.lab.keeper.service.OperationLogService;
import com.lab.keeper.vo.OperationLogExcelVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public PageResult<OperationLog> listLogs(String username, String module,
                                              LocalDate startDate, LocalDate endDate,
                                              int page, int size) {
        PageHelper.startPage(page, size);
        List<OperationLog> list = operationLogMapper.selectList(username, module, startDate, endDate);
        PageInfo<OperationLog> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getTotal(), list);
    }

    @Override
    public void saveLog(OperationLog log) {
        operationLogMapper.insert(log);
    }

    @Override
    public void exportLogs(HttpServletResponse response, String username, String module,
                           LocalDate startDate, LocalDate endDate) throws IOException {
        List<OperationLog> list = operationLogMapper.selectList(username, module, startDate, endDate);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<OperationLogExcelVO> excelList = list.stream().map(log -> {
            OperationLogExcelVO vo = new OperationLogExcelVO();
            vo.setUsername(log.getUsername());
            vo.setModule(log.getModule());
            vo.setAction(log.getAction());
            vo.setMethod(log.getMethod());
            vo.setIp(log.getIp());
            vo.setStatusText(log.getStatus() == 0 ? "成功" : "失败");
            vo.setErrorMsg(log.getErrorMsg());
            vo.setCostTime(log.getCostTime());
            vo.setCreateTimeText(log.getCreateTime() != null ? log.getCreateTime().format(fmt) : "");
            return vo;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fileName = URLEncoder.encode("操作日志", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), OperationLogExcelVO.class)
                .sheet("操作日志")
                .doWrite(excelList);
    }
}
