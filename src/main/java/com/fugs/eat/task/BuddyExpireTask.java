package com.fugs.eat.task;

import com.fugs.eat.service.BuddyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每小时把到期的搭子置为“已结束”，避免过期帖继续出现在列表。
 * 列表查询本身也带 expire_time > NOW() 兜底，任务只负责状态收敛。
 */
@Component
public class BuddyExpireTask {

    private static final Logger log = LoggerFactory.getLogger(BuddyExpireTask.class);

    @Autowired
    private BuddyService buddyService;

    @Scheduled(cron = "${buddy.expire.cron:0 5 * * * ?}")
    public void closeExpired() {
        int count = buddyService.closeExpired();
        if (count > 0) {
            log.info("搭子到期收敛：关闭 {} 条", count);
        }
    }
}
