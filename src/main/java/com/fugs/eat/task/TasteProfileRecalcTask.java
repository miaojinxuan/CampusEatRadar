package com.fugs.eat.task;

import com.fugs.eat.service.TasteProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每日 03:10 全量重算画像；脏用户每 5 分钟批量重算一次。
 */
@Component
public class TasteProfileRecalcTask {

    private static final Logger log = LoggerFactory.getLogger(TasteProfileRecalcTask.class);

    @Autowired
    private TasteProfileService tasteProfileService;

    @Scheduled(cron = "${taste.recalc.cron:0 10 3 * * ?}")
    public void recalcDaily() {
        runOnce();
    }

    @Scheduled(fixedDelayString = "${taste.dirty.flush:300000}")
    public void flushDirty() {
        int done = tasteProfileService.flushDirty();
        if (done > 0) {
            log.info("画像脏重算完成：{} 个用户", done);
        }
    }

    /**
     * 供定时任务与测试共用，返回重算的用户数。
     */
    public int runOnce() {
        int count = tasteProfileService.recalcAll();
        log.info("画像全量重算完成：{} 个用户", count);
        return count;
    }
}
