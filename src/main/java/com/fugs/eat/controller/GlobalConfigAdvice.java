package com.fugs.eat.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 把模块开关暴露给所有 JSP，用于隐藏入口（例如关闭漂流瓶）。
 */
@ControllerAdvice
public class GlobalConfigAdvice {

    @Value("${bottle.enabled:true}")
    private boolean bottleEnabled;

    @ModelAttribute("bottleEnabled")
    public boolean bottleEnabled() {
        return bottleEnabled;
    }
}
