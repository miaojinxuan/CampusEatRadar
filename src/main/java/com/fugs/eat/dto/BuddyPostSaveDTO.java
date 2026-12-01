package com.fugs.eat.dto;

import lombok.Data;

import java.util.List;

/**
 * 发布饭搭子入参。startTime 使用 datetime-local 的 yyyy-MM-dd'T'HH:mm。
 */
@Data
public class BuddyPostSaveDTO {

    /** 从菜品详情发起时带上，可空。 */
    private Long dishId;
    private String title;
    private String content;
    private Integer activityType;
    private String location;
    private String startTime;
    private Integer maxMembers;
    private List<Long> tagIds;

    /** JSP 判断标签是否已选，避免在 EL 里对 null 列表调用 contains。 */
    public boolean hasTag(Long id) {
        return tagIds != null && id != null && tagIds.contains(id);
    }
}
