package com.fugs.eat.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 今日食签：当天摇中记录 + 连续天数。
 */
public class TodayPickVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String date;
    private int streak;
    private List<PickResultVO> items = new ArrayList<>();

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getStreak() {
        return streak;
    }

    public void setStreak(int streak) {
        this.streak = streak;
    }

    public List<PickResultVO> getItems() {
        return items;
    }

    public void setItems(List<PickResultVO> items) {
        this.items = items;
    }
}
