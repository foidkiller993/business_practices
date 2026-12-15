package ru.edu.pr13;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BatchResult {
    private final AtomicInteger success = new AtomicInteger();
    private final ConcurrentMap<String, String> errors = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, ProcessingResult> results = new ConcurrentHashMap<>();
    private final AtomicInteger forcedShutdowns = new AtomicInteger();
    private volatile int appliedPoolSize = 1;

    public void registerSuccess() {
        success.incrementAndGet();
    }

    public void registerSuccess(ProcessingResult pr) {
        success.incrementAndGet();
        if (pr != null && pr.documentId() != null) {
            results.put(pr.documentId(), pr);
        }
    }

    public void registerError(String id, String msg) {
        String key = (id == null || id.isBlank()) ? "unknown" : id;
        String val = (msg == null || msg.isBlank()) ? "error" : msg;
        errors.put(key, val);
    }

    public int successCount() {
        return success.get();
    }

    public ConcurrentMap<String, String> errors() {
        return errors;
    }

    public ConcurrentMap<String, ProcessingResult> results() {
        return results;
    }

    public void registerForcedShutdown() {
        forcedShutdowns.incrementAndGet();
    }

    public int forcedShutdownCount() {
        return forcedShutdowns.get();
    }

    public void setAppliedPoolSize(int appliedPoolSize) {
        this.appliedPoolSize = appliedPoolSize;
    }

    public int appliedPoolSize() {
        return appliedPoolSize;
    }

    // Вариант 10 (Часть Б): подсчёт принудительных завершений пула (shutdownNow)
    public static int addForcedShutdownCount(BatchResult r) {
        if (r == null) {
            return 0;
        }
        return r.forcedShutdownCount();
    }
}
