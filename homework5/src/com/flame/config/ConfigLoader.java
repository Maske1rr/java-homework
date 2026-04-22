package com.flame.config;

import com.flame.flame.AffineTransform;
import com.flame.flame.VariationType;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ConfigLoader {
    public static Config load(String[] args) throws IOException {
        Config cfg = new Config();
        cfg.width = 1920;
        cfg.height = 1080;
        cfg.seed = 5L;
        cfg.iterationCount = 2500L;
        cfg.outputPath = "result.png";
        cfg.threads = 1;
        CommandLineParser.CommandLineOptions cli = CommandLineParser.parse(args);

        if (cli.configPath != null) {
            Config jsonCfg = JsonConfigLoader.loadFromFile(cli.configPath);
            if (jsonCfg != null) {
                cfg.width = jsonCfg.width;
                cfg.height = jsonCfg.height;
                cfg.iterationCount = jsonCfg.iterationCount;
                cfg.outputPath = jsonCfg.outputPath;
                cfg.threads = jsonCfg.threads;
                cfg.seed = jsonCfg.seed;
                if (jsonCfg.affineParams != null && !jsonCfg.affineParams.isEmpty()) {
                    cfg.affineParams = jsonCfg.affineParams;
                }
                if (jsonCfg.variations != null && !jsonCfg.variations.isEmpty()) {
                    cfg.variations = jsonCfg.variations;
                }
            }
        }

        if (cli.width != null) {
            cfg.width = cli.width;
        }
        if (cli.height != null) {
            cfg.height = cli.height;
        }
        if (cli.iterationCount != null) {
            cfg.iterationCount = cli.iterationCount;
        }
        if (cli.outputPath != null && !cli.outputPath.isBlank()) {
            cfg.outputPath = cli.outputPath;
        }
        if (cli.threads != null) {
            cfg.threads = cli.threads;
        }
        if (cli.seed != null) {
            cfg.seed = cli.seed;
        }
        if (cli.affineParams != null && !cli.affineParams.isEmpty()) {
            cfg.affineParams = cli.affineParams;
        }
        if (cli.functions != null && !cli.functions.isEmpty()) {
            cfg.variations = cli.functions;
        }

        if (cfg.affineParams == null || cfg.affineParams.isEmpty()) {
            cfg.affineParams.clear();
            cfg.affineParams.add(new AffineTransform(1, 0, 0, 1, 0, 0));
        }
        if (cfg.variations == null || cfg.variations.isEmpty()) {
            cfg.variations.clear();
            cfg.variations.put(VariationType.LINEAR, 1.0);
        }
        return cfg;
    }
}
