package com.mx.core.infrastructure.persistence.mapper.lottery;

import com.mx.core.domain.model.lottery.LotteryDraw;
import com.mx.core.infrastructure.persistence.entity.lottery.LotteryDrawEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper entre entidad JPA y modelo de dominio para sorteos.
 */
@Mapper(componentModel = "spring")
public interface LotteryDrawPersistenceMapper {

    @Mapping(target = "numbers", expression = "java(numbersToString(domain.getNumbers()))")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    LotteryDrawEntity toEntity(LotteryDraw domain);

    @Mapping(target = "numbers", expression = "java(stringToNumbers(entity.getNumbers()))")
    LotteryDraw toDomain(LotteryDrawEntity entity);

    default String numbersToString(List<Integer> numbers) {
        if (numbers == null || numbers.isEmpty()) {
            return "";
        }
        return numbers.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    default List<Integer> stringToNumbers(String numbersStr) {
        if (numbersStr == null || numbersStr.isEmpty()) {
            return List.of();
        }
        return Arrays.stream(numbersStr.split(","))
                .map(String::trim)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
    }
}

