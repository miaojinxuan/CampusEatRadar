package com.fugs.eat.task;

import com.fugs.eat.service.BottleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每日 04:10 处理漂流瓶：到期标过期，过期 30 天清空正文。
 */
@Component
public class BottleExpireTask {

    @Autowired
    private BottleService bottleService;

    @Scheduled(cron = "${bottle.expire.cron:0 10 4 * * ?}")
    public void run() {
        bottleService.expire();
    }
}
