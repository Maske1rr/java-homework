package com.flame.config;

import com.flame.flame.VariationType;

public class ValidationUtils {
    public static void validate(Config cfg) {
        if (cfg.width <= 0) {
            throw new IllegalArgumentException("width должен быть > 0");
        }
        if (cfg.height <= 0) {
            throw new IllegalArgumentException("height должен быть > 0");
        }
        if (cfg.iterationCount <= 0) {
            throw new IllegalArgumentException("iterationCount должен быть > 0");
        }
        if (cfg.threads < 1 || cfg.threads > 64) {
            throw new IllegalArgumentException("threads должен быть в диапазоне [1..64]");
        }
        if (cfg.outputPath == null || cfg.outputPath.isBlank()) {
            throw new IllegalArgumentException("outputPath обязателен");
        }
        if (cfg.affineParams == null || cfg.affineParams.isEmpty()) {
            throw new IllegalArgumentException("Не заданы affineParams");
        }
        if (cfg.variations == null || cfg.variations.isEmpty()) {
            throw new IllegalArgumentException("Не заданы variations");
        }
        double sum = cfg.variations.values().stream().mapToDouble(Double::doubleValue).sum();
        if (sum <= 0.0) {
            throw new IllegalArgumentException("Сумма весов вариаций должна быть > 0");
        }
    }
}

