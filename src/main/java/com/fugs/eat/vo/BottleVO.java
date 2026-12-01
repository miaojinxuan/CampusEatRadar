package com.fugs.eat.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 漂流瓶卡片 / 详情出参。
 * authorLabel 是匿名展示名，不返回真实昵称；mine=true 时才允许作者操作。
 */
@Data
public class BottleVO {

    private Long id;
    /** 仅后台与作者判断使用，JSON 不返回，保证匿名 */
    @JsonIgnore
    private Long userId;
    private Integer type;
    private String typeDesc;
    private String content;
    private Long dishId;
    private String dishName;
    private Long stallId;
    private Long canteenId;
    private String canteenName;
    private Integer status;
    private String statusDesc;
    private Integer replyCnt;
    private Integer reportCnt;
    private String auditReason;
    /** 后台审核展示：机器风险分、来源与命中规则 */
    private Integer riskScore;
    private Integer moderationSource;
    private String moderationSourceDesc;
    private String moderationReason;
    @JsonIgnore
    private LocalDateTime expireTime;
    @JsonIgnore
    private LocalDateTime createTime;
    /** 例如“2 小时前” */
    private String ageDesc;
    /** “二食堂的同学 / 同校同学”，不暴露昵称 */
    private String authorLabel;
    private boolean mine;
    private boolean replied;
    private boolean reported;
    private boolean canReply;
    /** 被捞取次数，用于“无人回应”加权 */
    private int pickCnt;
    /** 当前用户捞到时的动作：0未回应 1已回应 2已举报 */
    private Integer pickActed;
    /** 内部聚合字段：标签名逗号拼接，供分发计算 */
    @JsonIgnore
    private String tagNames;
    /** 我的回应列表中展示的回应内容/状态 */
    private String myReplyContent;
    private Integer myReplyStatus;
    private List<TagVO> tags = new ArrayList<>();
    private List<BottleReplyVO> replies = new ArrayList<>();
}
