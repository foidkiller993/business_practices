package ru.edu.pr13;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class BatchProcessor {
    public static final int MIN_POOL_SIZE = 1;
    public static final int MAX_POOL_SIZE = 8;
    // Вариант 10 (Часть А): ожидание завершения задач 5 секунд (5000 мс)
    public static final long DEFAULT_AWAIT_SECONDS = 5L;

    private final DocumentProcessor processor;
    private final long awaitTimeoutMillis;
    private volatile ExecutorService lastExecutor;

    public BatchProcessor(DocumentProcessor processor) {
        this(processor, TimeUnit.SECONDS.toMillis(DEFAULT_AWAIT_SECONDS));
    }

    // Вспомогательный конструктор для детерминированной проверки таймаута в тестах
    BatchProcessor(DocumentProcessor processor, long awaitTimeoutMillis) {
        if (processor == null) {
            throw new IllegalArgumentException("DocumentProcessor must not be null");
        }
        this.processor = processor;
        this.awaitTimeoutMillis = awaitTimeoutMillis;
    }

    public long getAwaitTimeoutMillis() {
        return awaitTimeoutMillis;
    }

    public boolean isLastExecutorShutdown() {
        ExecutorService exec = this.lastExecutor;
        return exec != null && exec.isShutdown();
    }

    public BatchResult processAll(List<Document> docs, int poolSize) {
        BatchResult result = new BatchResult();

        int effectivePool = Math.max(MIN_POOL_SIZE, Math.min(MAX_POOL_SIZE, poolSize));
        result.setAppliedPoolSize(effectivePool);

        List<Document> safeDocs = (docs == null) ? Collections.emptyList() : docs;
        ExecutorService executor = Executors.newFixedThreadPool(effectivePool);
        this.lastExecutor = executor;

        try {
            List<String> docKeys = new ArrayList<>();
            List<Future<ProcessingResult>> futures = new ArrayList<>();

            for (int i = 0; i < safeDocs.size(); i++) {
                final Document doc = safeDocs.get(i);
                final String key = (doc != null && doc.id() != null && !doc.id().isBlank())
                        ? doc.id()
                        : "doc#" + (i + 1);
                docKeys.add(key);

                Callable<ProcessingResult> task = new Callable<ProcessingResult>() {
                    @Override
                    public ProcessingResult call() {
                        return processor.process(doc);
                    }
                };
                futures.add(executor.submit(task));
            }

            for (int i = 0; i < futures.size(); i++) {
                String key = docKeys.get(i);
                try {
                    ProcessingResult pr = futures.get(i).get();
                    result.registerSuccess(pr);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    result.registerError(key, cause != null ? cause.getMessage() : e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    result.registerError(key, "interrupted");
                    break;
                }
            }
        } finally {
            // Вариант 10 (Часть А): shutdown -> awaitTermination(5s) -> при таймауте/прерывании shutdownNow
            executor.shutdown();
            try {
                if (!executor.awaitTermination(awaitTimeoutMillis, TimeUnit.MILLISECONDS)) {
                    executor.shutdownNow();
                    result.registerForcedShutdown();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                result.registerForcedShutdown();
                Thread.currentThread().interrupt();
            }
        }

        return result;
    }
}
