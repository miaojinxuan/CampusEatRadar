package com.fugs.eat.task;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fugs.eat.service.ScoreService;
import org.junit.Test;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 定时任务只做两件事：调全站重算、打印“重算 N 条菜品”。
 * 用桩 Service 验证日志口径，避免测试真的改库。
 */
public class M4RecalcTaskTest {

    @Test
    public void runOnceLogsRecalculatedCount() throws Exception {
        ScoreService stub = new ScoreService() {
            @Override
            public void recalcDish(Long dishId) {
            }

            @Override
            public int recalcAll() {
                return 42;
            }
        };

        ScoreRecalcTask task = new ScoreRecalcTask();
        Field field = ScoreRecalcTask.class.getDeclaredField("scoreService");
        field.setAccessible(true);
        field.set(task, stub);

        Logger logger = (Logger) LoggerFactory.getLogger(ScoreRecalcTask.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        try {
            assertEquals(42, task.runOnce());
            String message = appender.list.get(0).getFormattedMessage();
            assertTrue("日志应包含重算条数，实际：" + message, message.contains("重算 42 条菜品"));
        } finally {
            logger.detachAppender(appender);
        }
    }
}
