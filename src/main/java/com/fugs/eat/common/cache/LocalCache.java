package com.fugs.eat.common.cache;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 单机内存缓存：
 * - put/get：带 TTL 的键值缓存
 * - increment：固定窗口计数，用于限流
 *
 * <p>惰性清理且不设容量上限，调用方需保证 key 基数可控（如按用户 ID），
 * 否则长期运行会持续增长。课设单机够用；多实例部署要换 Redis。</p>
 */
public class LocalCache<K, V> {

    private final ConcurrentHashMap<K, Entry<V>> store = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<K, Counter> counters = new ConcurrentHashMap<>();

    /** 写入并设置 TTL；key 为 null 时忽略，避免产生无意义的 null 键。 */
    public void put(K key, V value, long ttlMillis) {
        if (key == null) {
            return;
        }
        store.put(key, new Entry<>(value, System.currentTimeMillis() + ttlMillis));
    }

    /** 读取时惰性过期：命中过期项立即删除并返回 null，无后台清理线程。 */
    public V get(K key) {
        if (key == null) {
            return null;
        }
        Entry<V> entry = store.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.expireAt <= System.currentTimeMillis()) {
            store.remove(key, entry);
            return null;
        }
        return entry.value;
    }

    /** 复用 get 的过期语义，避免把已过期 key 判为存在。 */
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public void remove(K key) {
        if (key != null) {
            store.remove(key);
        }
    }

    /**
     * 固定窗口计数：窗口内第一次调用返回 1，之后递增。
     */
    public int increment(K key, long windowMillis) {
        Counter counter = counters.compute(key, (k, old) -> {
            long now = System.currentTimeMillis();
            if (old == null || old.expireAt <= now) {
                return new Counter(1, now + windowMillis);
            }
            old.count++;
            return old;
        });
        return counter.count;
    }

    /** 手动清空计数，用于测试或提前解锁限流。 */
    public void resetCounter(K key) {
        if (key != null) {
            counters.remove(key);
        }
    }

    /** 仅统计键值缓存条目数（不含限流计数器），便于监控。 */
    public int size() {
        return store.size();
    }

    /**
     * 主动清理已过期条目（键值缓存与限流计数器）。
     * 用于 key 基数不可控的场景（如随机 captchaId），避免过期键长期占用内存。
     *
     * @return 清理掉的条目数
     */
    public int purgeExpired() {
        long now = System.currentTimeMillis();
        int before = store.size() + counters.size();
        store.entrySet().removeIf(entry -> entry.getValue().expireAt <= now);
        counters.entrySet().removeIf(entry -> entry.getValue().expireAt <= now);
        return before - store.size() - counters.size();
    }

    private static final class Entry<V> {
        private final V value;
        private final long expireAt;

        private Entry(V value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }
    }

    private static final class Counter {
        private int count;
        private final long expireAt;

        private Counter(int count, long expireAt) {
            this.count = count;
            this.expireAt = expireAt;
        }
    }
}
