package com.flame.generator;

import com.flame.config.Config;
import com.flame.flame.AffineTransform;
import com.flame.flame.VariationType;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MultiThreadFlameGenerator implements IFlameGenerator {
    private final Config config;

    public MultiThreadFlameGenerator(Config config) {
        this.config = config;
    }

    @Override
    public BufferedImage generate() throws IOException, InterruptedException {
        logInfo("Начало многопоточной генерации...");

        int width = config.width;
        int height = config.height;
        int nAffines = Math.max(1, config.affineParams.size());

        long iterations = config.iterationCount;
        int threads = Math.max(1, config.threads);

        long base = iterations / threads;
        long rem = iterations % threads;

        ExecutorService exec = Executors.newFixedThreadPool(threads);
        List<FlameGeneratorTask> tasks = new ArrayList<>();

        // Подготовка вариаций в виде списка пар и суммы весов
        List<Map.Entry<VariationType, Double>> varEntries = new ArrayList<>(config.variations.entrySet());
        double varTotal = varEntries.stream().mapToDouble(Map.Entry::getValue).sum();
        if (varTotal <= 0) {
            varTotal = 1.0;
        }

        long cursor = 0;
        long startTime = System.currentTimeMillis();
        ProgressTracker tracker = new ProgressTracker(iterations);
        tracker.start();
        for (int t = 0; t < threads; t++) {
            long chunk = base + (t < rem ? 1 : 0);
            long start = cursor;
            long end = start + chunk;
            cursor = end;

            long seed = config.seed + (long) t * 1_000_000L;
            FlameGeneratorTask task = new FlameGeneratorTask(start, end, width, height, config.affineParams, varEntries, varTotal, seed, tracker);
            tasks.add(task);
            exec.submit(task);
        }

        exec.shutdown();
        boolean finished = exec.awaitTermination(1, TimeUnit.HOURS);
        if (!finished) {
            throw new IOException("Timeout waiting for threads");
        }

        com.flame.util.Logger.info("Объединение результатов...");
        int[][][] global = new int[height][width][nAffines];
        for (FlameGeneratorTask task : tasks) {
            int[][][] local = task.getCounts();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    for (int a = 0; a < nAffines; a++) {
                        global[y][x][a] += local[y][x][a];
                    }
                }
            }
        }

        tracker.stop();
        com.flame.util.Logger.info("Рендеринг изображения (многопоточный)...");
        BufferedImage img = ImageRenderer.render(global, config);
        long duration = System.currentTimeMillis() - startTime;
        com.flame.util.Logger.info("Генерация завершена (многопоточно) за " + duration + " мс");
        return img;
    }

    private static String timeStamp() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    private static void logInfo(String msg) {
        System.out.println("[" + timeStamp() + "] [INFO] " + msg);
    }
}
