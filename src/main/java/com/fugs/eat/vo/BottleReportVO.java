package com.fugs.eat.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台举报列表项：带目标正文与状态，便于管理员直接判断。
 */
@Data
public class BottleReportVO {

    private Long id;
    private Integer targetType;
    private Long targetId;
    private Long userId;
    private String reason;
    private Integer handled;
    private LocalDateTime createTime;
    private String targetContent;
    private Integer targetStatus;
}
