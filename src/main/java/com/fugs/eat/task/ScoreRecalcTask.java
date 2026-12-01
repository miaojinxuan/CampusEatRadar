package com.fugs.eat.task;

import com.fugs.eat.service.ScoreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每日 03:10 全站重算评分；审核/删除时仍走 ScoreService 单菜品即时重算。
 */
@Component
public class ScoreRecalcTask {

    private static final Logger log = LoggerFactory.getLogger(ScoreRecalcTask.class);

    @Autowired
    private ScoreService scoreService;

    @Scheduled(cron = "${score.recalc.cron:0 10 3 * * ?}")
    public void recalcDaily() {
        runOnce();
    }

    /**
     * 供定时任务与测试共用，返回重算的菜品数。
     */
    public int runOnce() {
        int count = scoreService.recalcAll();
        log.info("评分全站重算完成：重算 {} 条菜品", count);
        return count;
    }
}
