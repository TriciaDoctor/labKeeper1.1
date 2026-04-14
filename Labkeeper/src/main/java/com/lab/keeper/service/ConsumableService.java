package com.lab.keeper.service;

import com.lab.keeper.dto.ConsumableDTO;
import com.lab.keeper.common.result.PageResult;
import com.lab.keeper.vo.ConsumableVO;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public interface ConsumableService {

    PageResult<ConsumableVO> listConsumables(String name, String code, Long categoryId,
                                             Boolean stockWarning, int page, int size);

    ConsumableVO getById(Long id);

    void addConsumable(ConsumableDTO dto);

    void updateConsumable(ConsumableDTO dto);

    void deleteConsumable(Long id);

    void exportConsumables(HttpServletResponse response, String name, String code,
                           Long categoryId, Boolean stockWarning) throws IOException;
}
