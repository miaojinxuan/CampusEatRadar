package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 搭子帖展示对象：列表页带匹配分与共同标签，详情页附带申请状态。
 */
@Data
public class BuddyPostVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FULL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private Long id;
    private Long userId;
    private String authorName;
    private Integer authorCredit;
    /** 关联菜品，可空；有菜品时页面展示“一起吃什么”。 */
    private Long dishId;
    private String dishName;
    private String stallName;
    private String canteenName;
    private String title;
    private String content;
    private Integer activityType;
    private String activityDesc;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime expireTime;
    private Integer maxMembers;
    private Integer joinedCount;
    private Integer status;
    private String statusDesc;
    private LocalDateTime createTime;

    private List<TagVO> tags;
    /** 与当前用户的共同标签名，用于展示可解释的匹配理由。 */
    private List<String> commonTags;
    private double matchScore;
    private Integer myApplyStatus;
    private boolean owner;
    private boolean canApply;
    /** 是否可查看/发送站内信：发起人或已通过成员。 */
    private boolean canMessage;

    public String getStartTimeText() {
        return startTime == null ? "" : startTime.format(FULL);
    }

    public String getStartTimeShort() {
        return startTime == null ? "" : startTime.format(SHORT);
    }

    public String getCreateTimeText() {
        return createTime == null ? "" : createTime.format(SHORT);
    }
}
