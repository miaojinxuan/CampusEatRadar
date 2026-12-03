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

    /** M16 亮点功能总开关与批次 A 三个功能开关，用于 JSP 隐藏片段。 */
    @Value("${highlight.enabled:true}")
    private boolean highlightEnabled;

    @Value("${highlight.food-pulse.enabled:true}")
    private boolean highlightFoodPulseEnabled;

    @Value("${highlight.combo-rank.enabled:true}")
    private boolean highlightComboEnabled;

    @Value("${highlight.meal-calendar.enabled:true}")
    private boolean highlightMealCalendarEnabled;

    @Value("${highlight.three-cards.enabled:true}")
    private boolean highlightThreeCardsEnabled;

    @Value("${highlight.wrapped.enabled:true}")
    private boolean highlightWrappedEnabled;

    @Value("${highlight.taste-neighbors.enabled:true}")
    private boolean highlightTasteNeighborsEnabled;

    @Value("${highlight.wish-board.enabled:true}")
    private boolean highlightWishBoardEnabled;

    @Value("${highlight.review-trust.enabled:true}")
    private boolean highlightReviewTrustEnabled;

    @ModelAttribute("bottleEnabled")
    public boolean bottleEnabled() {
        return bottleEnabled;
    }

    @ModelAttribute("highlightEnabled")
    public boolean highlightEnabled() {
        return highlightEnabled;
    }

    @ModelAttribute("highlightFoodPulseEnabled")
    public boolean highlightFoodPulseEnabled() {
        return highlightFoodPulseEnabled;
    }

    @ModelAttribute("highlightComboEnabled")
    public boolean highlightComboEnabled() {
        return highlightComboEnabled;
    }

    @ModelAttribute("highlightMealCalendarEnabled")
    public boolean highlightMealCalendarEnabled() {
        return highlightMealCalendarEnabled;
    }

    @ModelAttribute("highlightThreeCardsEnabled")
    public boolean highlightThreeCardsEnabled() {
        return highlightThreeCardsEnabled;
    }

    @ModelAttribute("highlightWrappedEnabled")
    public boolean highlightWrappedEnabled() {
        return highlightWrappedEnabled;
    }

    @ModelAttribute("highlightTasteNeighborsEnabled")
    public boolean highlightTasteNeighborsEnabled() {
        return highlightTasteNeighborsEnabled;
    }

    @ModelAttribute("highlightWishBoardEnabled")
    public boolean highlightWishBoardEnabled() {
        return highlightWishBoardEnabled;
    }

    @ModelAttribute("highlightReviewTrustEnabled")
    public boolean highlightReviewTrustEnabled() {
        return highlightReviewTrustEnabled;
    }
}
