package com.fugs.eat.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口级防重复提交，由 RepeatSubmitInterceptor 读取。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RepeatSubmit {

    /**
     * 间隔毫秒数，小于该时间的相同请求视为重复。
     */
    int interval() default 3000;

    String message() default "请勿重复提交";
}
