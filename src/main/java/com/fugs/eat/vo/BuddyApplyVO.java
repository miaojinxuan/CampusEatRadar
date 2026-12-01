package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 搭子申请展示对象。
 */
@Data
public class BuddyApplyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private Long id;
    private Long postId;
    private Long userId;
    private String userName;
    private String message;
    private Integer status;
    private String statusDesc;
    private LocalDateTime createTime;

    public String getCreateTimeText() {
        return createTime == null ? "" : createTime.format(SHORT);
    }
}
