package com.mx.core.interfaces.rest.mapper.lottery;

import com.mx.core.domain.model.lottery.LotteryDraw;
import com.mx.core.domain.model.lottery.NumberAnalysis;
import com.mx.core.interfaces.rest.dto.lottery.LotteryDrawResponse;
import com.mx.core.interfaces.rest.dto.lottery.NumberAnalysisResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper entre modelos de dominio y DTOs REST para lotería.
 */
@Mapper(componentModel = "spring")
public interface LotteryRestMapper {

    @Mapping(target = "sum", expression = "java(draw.getSum())")
    @Mapping(target = "evenCount", expression = "java(draw.countEvenNumbers())")
    @Mapping(target = "oddCount", expression = "java(draw.countOddNumbers())")
    LotteryDrawResponse toResponse(LotteryDraw draw);

    NumberAnalysisResponse toResponse(NumberAnalysis analysis);
}

