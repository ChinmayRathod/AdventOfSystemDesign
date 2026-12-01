package com.design.shortenurl.service;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.stereotype.Component;

import com.design.shortenurl.repository.LinkRepository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class ClickCounter {
    private final ArrayBlockingQueue<String> pending = new ArrayBlockingQueue<>(10_000);
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final LinkRepository repository;

    public ClickCounter(LinkRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    void start() {
        worker.submit(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    String code = pending.take();
                    repository.incrementClickCount(code);
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                } catch (RuntimeException error) {
                    // Best-effort counts may be dropped when storage is unavailable.
                }
            }
        });
    }

    public void record(String code) {
        pending.offer(code);
    }

    @PreDestroy
    void stop() {
        worker.shutdownNow();
    }
}
