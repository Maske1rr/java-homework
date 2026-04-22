package com.flame.generator;

import com.flame.config.Config;
import com.flame.flame.AffineTransform;
import com.flame.flame.Point;
import com.flame.flame.Variation;
import com.flame.flame.VariationType;
import com.flame.flame.LinearVariation;
import com.flame.flame.SinusoidalVariation;
import com.flame.flame.SphericalVariation;
import com.flame.flame.SwirlVariation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

public class FlameGenerator implements IFlameGenerator {
    private final Config config;
    private final Random random;

    public FlameGenerator(Config config) {
        this.config = config;
        this.random = new Random(config.seed);
    }

    @Override
    public BufferedImage generate() {
        com.flame.util.Logger.info("Начало однопоточной генерации с 1 потоком");
        long startTime = System.currentTimeMillis();

        int width = config.width;
        int height = config.height;
        int nAffines = Math.max(1, config.affineParams.size());

        int[][][] counts = new int[height][width][nAffines];

        Map<VariationType, Variation> varImpl = new HashMap<>();
        varImpl.put(VariationType.LINEAR, new LinearVariation());
        varImpl.put(VariationType.SINUSOIDAL, new SinusoidalVariation());
        varImpl.put(VariationType.SPHERICAL, new SphericalVariation());
        varImpl.put(VariationType.SWIRL, new SwirlVariation());

        List<Map.Entry<VariationType, Double>> varEntries = new ArrayList<>(config.variations.entrySet());
        double varTotal = varEntries.stream().mapToDouble(Map.Entry::getValue).sum();
        if (varTotal <= 0) {
            varTotal = 1.0;
        }

        long iterations = config.iterationCount;

        ProgressTracker tracker = new ProgressTracker(iterations);
        tracker.start();

        double x = random.nextDouble() * 4.0 - 2.0;
        double y = random.nextDouble() * 4.0 - 2.0;

        for (long i = 0; i < iterations; i++) {
            int aIdx = random.nextInt(nAffines);
            AffineTransform at = config.affineParams.get(aIdx);

            Point p1 = applyAffine(x, y, at);

            double r = random.nextDouble() * varTotal;
            VariationType chosen = varEntries.get(0).getKey();
            double acc = 0.0;
            for (Map.Entry<VariationType, Double> e : varEntries) {
                acc += e.getValue();
                if (r <= acc) {
                    chosen = e.getKey();
                    break;
                }
            }

            Variation var = varImpl.getOrDefault(chosen, varImpl.get(VariationType.LINEAR));

            Point p2 = applyVariation(p1, var);
            x = p2.x();
            y = p2.y();

            int px = (int) ((x + 2.0) / 4.0 * width);
            int py = (int) ((y + 2.0) / 4.0 * height);

            if (px >= 0 && px < width && py >= 0 && py < height) {
                counts[py][px][aIdx]++;
            }
            tracker.increment(1);
        }
        tracker.stop();
        com.flame.util.Logger.info("Рендеринг изображения (однопоточный)...");
        BufferedImage img = ImageRenderer.render(counts, config);
        long duration = System.currentTimeMillis() - startTime;
        com.flame.util.Logger.info("Генерация завершена за " + duration + " мс");
        return img;
    }

    private int selectIndexByWeights(double[] weights) {
        double sum = 0;
        for (double w : weights) {
            sum += w;
        }
        double r = random.nextDouble() * sum;
        double acc = 0;
        for (int i = 0; i < weights.length; i++) {
            acc += weights[i];
            if (r <= acc) {
                return i;
            }
        }
        return weights.length - 1;
    }

    private Point applyAffine(double x, double y, AffineTransform t) {
        return t.apply(x, y);
    }

    private Point applyVariation(Point p, Variation var) {
        return var.apply(p.x(), p.y());
    }

    private static String timeStamp() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    private static void logInfo(String msg) {
        System.out.println("[" + timeStamp() + "] [INFO] " + msg);
    }
}

