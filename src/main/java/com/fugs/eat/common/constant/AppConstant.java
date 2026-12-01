package com.fugs.eat.common.constant;

/**
 * 全局常量。
 */
public final class AppConstant {

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;

    public static final long UPLOAD_MAX_SIZE = 5L * 1024 * 1024;
    public static final long UPLOAD_MAX_PIXELS = 40_000_000L;
    public static final String UPLOAD_ALLOWED_EXT = "jpg,jpeg,png";

    public static final String CSRF_HEADER = "X-CSRF-Token";
    public static final String CSRF_PARAM = "_csrf";

    private AppConstant() {
    }
}
