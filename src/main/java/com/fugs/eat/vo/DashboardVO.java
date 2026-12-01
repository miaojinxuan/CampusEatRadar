package com.fugs.eat.vo;

import java.io.Serializable;

/**
 * Dashboard KPI 聚合。
 */
public class DashboardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int pendingReview;
    private int pendingReport;
    private int pendingAppeal;
    private int pendingSpot;
    private int todayPicks;
    /** M12：在售但未录入营养的菜品数，用于后台侧边栏角标。 */
    private int nutritionMissing;
    /** M13：待审搭子数与待审标签数。 */
    private int pendingBuddy;
    private int pendingTag;

    public int getPendingReview() {
        return pendingReview;
    }

    public void setPendingReview(int pendingReview) {
        this.pendingReview = pendingReview;
    }

    public int getPendingReport() {
        return pendingReport;
    }

    public void setPendingReport(int pendingReport) {
        this.pendingReport = pendingReport;
    }

    public int getPendingAppeal() {
        return pendingAppeal;
    }

    public void setPendingAppeal(int pendingAppeal) {
        this.pendingAppeal = pendingAppeal;
    }

    public int getPendingSpot() {
        return pendingSpot;
    }

    public void setPendingSpot(int pendingSpot) {
        this.pendingSpot = pendingSpot;
    }

    public int getTodayPicks() {
        return todayPicks;
    }

    public void setTodayPicks(int todayPicks) {
        this.todayPicks = todayPicks;
    }

    public int getNutritionMissing() {
        return nutritionMissing;
    }

    public void setNutritionMissing(int nutritionMissing) {
        this.nutritionMissing = nutritionMissing;
    }

    public int getPendingBuddy() {
        return pendingBuddy;
    }

    public void setPendingBuddy(int pendingBuddy) {
        this.pendingBuddy = pendingBuddy;
    }

    public int getPendingTag() {
        return pendingTag;
    }

    public void setPendingTag(int pendingTag) {
        this.pendingTag = pendingTag;
    }
}
