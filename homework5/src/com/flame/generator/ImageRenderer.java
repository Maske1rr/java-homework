package com.flame.generator;

import com.flame.config.Config;

import java.awt.image.BufferedImage;
import java.awt.Color;

public class ImageRenderer {
    public static BufferedImage render(int[][][] counts, Config config) {
        int height = counts.length;
        int width = counts[0].length;
        int nAffines = counts[0][0].length;

        int max = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int t = 0; t < nAffines; t++) {
                    if (counts[y][x][t] > max) {
                        max = counts[y][x][t];
                    }
                }
            }
        }

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        double denom = Math.log(max + 1.0);
        if (denom <= 0) {
            denom = 1.0;
        }

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double rSum = 0.0;
                double gSum = 0.0;
                double bSum = 0.0;
                for (int t = 0; t < nAffines; t++) {
                    int c = counts[y][x][t];
                    double normalized = Math.log(c + 1.0) / denom;
                    double v = Math.sqrt(normalized);
                    float hue = (float) t / Math.max(1, nAffines);
                    int rgbFull = Color.HSBtoRGB(hue, 1.0f, 1.0f);
                    int rr = (rgbFull >> 16) & 0xFF;
                    int gg = (rgbFull >> 8) & 0xFF;
                    int bb = rgbFull & 0xFF;
                    rSum += v * rr;
                    gSum += v * gg;
                    bSum += v * bb;
                }
                int r = Math.min(255, (int) Math.round(rSum));
                int g = Math.min(255, (int) Math.round(gSum));
                int b = Math.min(255, (int) Math.round(bSum));
                int rgb = (r << 16) | (g << 8) | b;
                img.setRGB(x, y, rgb);
            }
        }

        return img;
    }
}
