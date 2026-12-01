package com.fugs.eat.service.impl;

import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.vo.PickHistoryItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * 摇一摇类型历史：只放本机内存，不写数据库。
 *
 * <p>每个用户保留最近若干次结果，用于避免连续摇出同类型。
 * 应用重启后历史丢失，可接受；多实例部署需换成 Redis。</p>
 */
@Service
public class PickHistoryStore {

    private final LocalCache<Long, Deque<PickHistoryItem>> cache = new LocalCache<>();

    @Value("${pick.type-cooldown.enabled:true}")
    private boolean enabled;

    @Value("${pick.history-size:8}")
    private int historySize;

    @Value("${pick.history-ttl-hours:24}")
    private long ttlHours;

    public List<PickHistoryItem> recent(Long userId) {
        if (!enabled || userId == null) {
            return Collections.emptyList();
        }
        Deque<PickHistoryItem> deque = cache.get(userId);
        if (deque == null) {
            return Collections.emptyList();
        }
        synchronized (deque) {
            return new ArrayList<>(deque);
        }
    }

    public void record(Long userId, PickHistoryItem item) {
        if (!enabled || userId == null || item == null) {
            return;
        }
        Deque<PickHistoryItem> deque;
        synchronized (this) {
            deque = cache.get(userId);
            if (deque == null) {
                deque = new ArrayDeque<>();
                cache.put(userId, deque, ttlMillis());
            }
        }
        synchronized (deque) {
            deque.addFirst(item);
            int max = Math.max(1, Math.min(historySize, 20));
            while (deque.size() > max) {
                deque.removeLast();
            }
        }
        cache.put(userId, deque, ttlMillis());
    }

    public void clear(Long userId) {
        cache.remove(userId);
    }

    private long ttlMillis() {
        long hours = Math.max(1, Math.min(ttlHours, 168));
        return hours * 60L * 60L * 1000L;
    }
}
