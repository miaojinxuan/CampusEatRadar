package com.fugs.eat.dto;

import lombok.Data;

/**
 * 举报入参：targetType 1 瓶子 / 2 回应。
 */
@Data
public class BottleReportDTO {

    private Integer targetType;
    private Long targetId;
    private String reason;
}
