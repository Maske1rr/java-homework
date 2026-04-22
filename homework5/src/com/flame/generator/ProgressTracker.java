package com.flame.generator;

import java.util.concurrent.atomic.AtomicLong;

import com.flame.util.Logger;

public class ProgressTracker {
    private final long totalIterations;
    private final AtomicLong currentIteration = new AtomicLong(0);
    private volatile boolean running = false;
    private Thread reporter;

    public ProgressTracker(long totalIterations) {
        this.totalIterations = Math.max(1, totalIterations);
    }

    public void start() {
        running = true;
        reporter = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    int last = -1;
                    while (running) {
                        int pct = getPercent();
                        if (pct != last && pct % 10 == 0) {
                            Logger.infoProgress(pct, "Generating");
                            last = pct;
                        }
                        Thread.sleep(1000);
                    }
                } catch (InterruptedException e) {
                }
            }
        });
        reporter.setDaemon(true);
        reporter.start();
    }

    public void stop() {
        running = false;
        if (reporter != null) {
            reporter.interrupt();
        }
    }

    public void increment(long count) {
        currentIteration.addAndGet(count);
    }

    public int getPercent() {
        long cur = currentIteration.get();
        return (int) Math.min(100, (cur * 100) / totalIterations);
    }
}
