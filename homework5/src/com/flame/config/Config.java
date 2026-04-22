package com.flame.config;

import com.flame.flame.AffineTransform;
import com.flame.flame.VariationType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Класс для хранения параметров конфигурации
public class Config {
    public int width = 800;
    public int height = 600;
    public long iterationCount = 500_000;
    public String outputPath = "flame.png";
    public int threads = 4;
    public long seed = 12345L;

    // Список аффинных преобразований
    public List<AffineTransform> affineParams = new ArrayList<>();

    // Словарь вариаций и их весов
    public Map<VariationType, Double> variations = new HashMap<>();

    public Config() {
        affineParams.add(new AffineTransform(0.85, 0.04, 0.0, -0.04, 0.85, 1.0));
        affineParams.add(new AffineTransform(0.2, -0.26, 0.0, 0.23, 0.22, 1.0));
        affineParams.add(new AffineTransform(-0.15, 0.28, 0.0, 0.26, 0.24, 0.5));
        affineParams.add(new AffineTransform(0.0, 0.0, 0.0, 0.0, 0.16, 0.0));

        variations.put(VariationType.SWIRL, 1.0);
        variations.put(VariationType.SINUSOIDAL, 0.8);
        variations.put(VariationType.SPHERICAL, 0.5);
        variations.put(VariationType.LINEAR, 0.3);
    }
}