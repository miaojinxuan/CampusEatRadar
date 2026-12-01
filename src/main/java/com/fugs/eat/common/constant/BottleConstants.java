package com.fugs.eat.common.constant;

/**
 * 漂流瓶口径：类型、状态与运营阈值。
 */
public final class BottleConstants {

    public static final String[] TYPE_LABELS = {"", "找饭搭子", "推荐一道菜", "许愿想吃"};
    public static final String[] STATUS_LABELS = {"待审核", "漂流中", "已封顶", "已过期", "已下线"};

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_DRIFTING = 1;
    public static final int STATUS_FULL = 2;
    public static final int STATUS_EXPIRED = 3;
    public static final int STATUS_OFFLINE = 4;

    /** 漂流瓶标签在 tag_rel 中的 target_type（M14 画像占用 5）。 */
    public static final int TARGET_TYPE_BOTTLE = 6;

    public static final int MAX_DAILY_CREATE = 3;
    public static final int MAX_DAILY_REFRESH = 5;
    public static final int MAX_DAILY_REPLY = 10;
    public static final int MAX_REPLY_PER_BOTTLE = 5;
    public static final int REPORT_OFFLINE_THRESHOLD = 3;
    public static final int EXPIRE_DAYS = 7;

    private BottleConstants() {
    }
}
