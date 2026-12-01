package com.design.shortenurl.service;

import org.springframework.stereotype.Component;

@Component
public class SnowflakeIdGenerator {
    private static final long EPOCH = 1796083200000L;
    private static final long SEQUENCE_MASK = 4095L;
    private long previousMillis = -1;
    private long sequence;

    public synchronized long nextId() {
        long now = System.currentTimeMillis();
        if (now < previousMillis) {
            throw new IllegalStateException("System clock moved backwards");
        }
        if (now == previousMillis) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            while (sequence == 0 && now <= previousMillis) {
                now = System.currentTimeMillis();
            }
        } else {
            sequence = 0;
        }
        previousMillis = now;
        return ((now - EPOCH) << 22) | sequence;
    }
}
