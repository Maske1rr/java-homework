package com.flame.generator;

import com.flame.config.Config;
import com.flame.flame.AffineTransform;
import com.flame.flame.Point;
import com.flame.flame.Variation;
import com.flame.flame.VariationType;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class FlameGeneratorTask implements Runnable {
    private final long startIter;
    private final long endIter;
    private final int width;
    private final int height;
    private final List<AffineTransform> affineParams;
    private final List<Map.Entry<VariationType, Double>> varEntries;
    private final double varTotal;
    private final long seed;

    private final int[][][] counts;
    private final com.flame.generator.ProgressTracker tracker;

    public FlameGeneratorTask(long startIter, long endIter, int width, int height,
                              List<AffineTransform> affineParams,
                              List<Map.Entry<VariationType, Double>> varEntries,
                              double varTotal, long seed,
                              com.flame.generator.ProgressTracker tracker) {
        this.startIter = startIter;
        this.endIter = endIter;
        this.width = width;
        this.height = height;
        this.affineParams = affineParams;
        this.varEntries = varEntries;
        this.varTotal = varTotal;
        this.seed = seed;
        this.counts = new int[height][width][Math.max(1, affineParams.size())];
        this.tracker = tracker;
    }

    @Override
    public void run() {
        Random rnd = new Random(seed);

        int nAffines = Math.max(1, affineParams.size());

        // Инициализация случайной начальной точки для этого потока
        double x = rnd.nextDouble() * 4.0 - 2.0;
        double y = rnd.nextDouble() * 4.0 - 2.0;

        for (long i = startIter; i < endIter; i++) {
            int aIdx = rnd.nextInt(nAffines);
            AffineTransform at = affineParams.get(aIdx);

            Point p1 = applyAffine(x, y, at);

            double r = rnd.nextDouble() * varTotal;
            VariationType chosen = varEntries.get(0).getKey();
            double acc = 0.0;
            for (Map.Entry<VariationType, Double> e : varEntries) {
                acc += e.getValue();
                if (r <= acc) {
                    chosen = e.getKey();
                    break;
                }
            }

            Variation var;
            switch (chosen) {
                case LINEAR:
                {
                    var = new com.flame.flame.LinearVariation();
                    break;
                }
                case SINUSOIDAL:
                {
                    var = new com.flame.flame.SinusoidalVariation();
                    break;
                }
                case SPHERICAL:
                {
                    var = new com.flame.flame.SphericalVariation();
                    break;
                }
                case SWIRL:
                {
                    var = new com.flame.flame.SwirlVariation();
                    break;
                }
                default:
                {
                    var = new com.flame.flame.LinearVariation();
                    break;
                }
            }

            Point p2 = var.apply(p1.x(), p1.y());
            x = p2.x();
            y = p2.y();

            int px = (int) ((x + 2.0) / 4.0 * width);
            int py = (int) ((y + 2.0) / 4.0 * height);

            if (px >= 0 && px < width && py >= 0 && py < height) {
                counts[py][px][aIdx]++;
            }
            if (tracker != null) {
                tracker.increment(1);
            }
        }
    }

    // Возвращает локальный массив счётчиков после выполнения
    public int[][][] getCounts() {
        return counts;
    }

    private Point applyAffine(double x, double y, AffineTransform t) {
        return t.apply(x, y);
    }
}
