package com.codesnippet.snippetplatform.lock;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class LockService {

    @Autowired
    private RedissonClient redissonClient;

    public RLock acquireSnippetLock(UUID snippetId) {
        String lockKey = "snippet:" + snippetId + ":edit";
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(10, 30, TimeUnit.SECONDS);
            if (acquired) {
                log.info("Lock acquired for snippet: {} by thread: {}",
                    snippetId, Thread.currentThread().getName());
                return lock;
            } else {
                log.warn("Failed to acquire lock for snippet: {} - already locked", snippetId);
                return null;
            }
        } catch (InterruptedException e) {
            log.error("Lock acquisition interrupted for snippet: {}", snippetId, e);
            Thread.currentThread().interrupt();
            return null;
        }
    }

    public void releaseLock(RLock lock) {
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.info("Lock released by thread: {}", Thread.currentThread().getName());
        }
    }
}
