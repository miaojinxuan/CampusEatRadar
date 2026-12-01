package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 搭子站内信展示对象；mine 标记是否为当前用户发出。
 */
@Data
public class BuddyMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private Long id;
    private Long postId;
    private Long fromUserId;
    private String fromName;
    private Long toUserId;
    private String toName;
    private String content;
    private LocalDateTime createTime;
    private boolean mine;

    public String getCreateTimeText() {
        return createTime == null ? "" : createTime.format(SHORT);
    }
}
