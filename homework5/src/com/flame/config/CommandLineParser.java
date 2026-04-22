package com.flame.config;

import com.flame.flame.AffineTransform;
import com.flame.flame.VariationType;

import java.util.*;

public class CommandLineParser {
    public static class CommandLineOptions {
        public String configPath;
        public Integer width;
        public Integer height;
        public Long iterationCount;
        public String outputPath;
        public Integer threads;
        public Long seed;
        public List<AffineTransform> affineParams = new ArrayList<>();
        public Map<VariationType, Double> functions = new LinkedHashMap<>();
    }

    public static CommandLineOptions parse(String[] args) {
        CommandLineOptions opts = new CommandLineOptions();
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            switch (a) {
                case "-w":
                case "--width":
                {
                    if (i + 1 < args.length) {
                        opts.width = tryParseInt(args[++i]);
                    }
                    break;
                }
                case "-h":
                case "--height":
                {
                    if (i + 1 < args.length) {
                        opts.height = tryParseInt(args[++i]);
                    }
                    break;
                }
                case "--seed":
                {
                    if (i + 1 < args.length) {
                        opts.seed = tryParseLong(args[++i]);
                    }
                    break;
                }
                case "-i":
                case "--iteration-count":
                {
                    if (i + 1 < args.length) {
                        opts.iterationCount = tryParseLong(args[++i]);
                    }
                    break;
                }
                case "-o":
                case "--output-path":
                {
                    if (i + 1 < args.length) {
                        opts.outputPath = args[++i];
                    }
                    break;
                }
                case "-t":
                case "--threads":
                {
                    if (i + 1 < args.length) {
                        opts.threads = tryParseInt(args[++i]);
                    }
                    break;
                }
                case "-ap":
                case "--affine-params":
                {
                    if (i + 1 < args.length) {
                        parseAffineParams(opts, args[++i]);
                    }
                    break;
                }
                case "-f":
                case "--functions":
                {
                    if (i + 1 < args.length) {
                        parseFunctions(opts, args[++i]);
                    }
                    break;
                }
                case "--config":
                {
                    if (i + 1 < args.length) {
                        opts.configPath = args[++i];
                    }
                    break;
                }
                default:
                {
                    break;
                }
            }
        }
        return opts;
    }

    private static Integer tryParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static Long tryParseLong(String s) {
        try {
            return Long.parseLong(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static void parseAffineParams(CommandLineOptions opts, String text) {
        String[] parts = text.split("/");
        for (String p : parts) {
            String[] nums = p.trim().split(",");
            if (nums.length != 6) {
                continue;
            }
            try {
                double a = Double.parseDouble(nums[0]);
                double b = Double.parseDouble(nums[1]);
                double c = Double.parseDouble(nums[2]);
                double d = Double.parseDouble(nums[3]);
                double e = Double.parseDouble(nums[4]);
                double f = Double.parseDouble(nums[5]);
                opts.affineParams.add(new AffineTransform(a, b, c, d, e, f));
            } catch (NumberFormatException ex) {
            }
        }
    }

    private static void parseFunctions(CommandLineOptions opts, String text) {
        String[] parts = text.split(",");
        for (String p : parts) {
            String[] kv = p.trim().split(":");
            if (kv.length != 2) {
                continue;
            }
            String name = kv[0].trim().toLowerCase(Locale.ROOT);
            double weight;
            try {
                weight = Double.parseDouble(kv[1].trim());
            } catch (NumberFormatException ex) {
                continue;
            }
            VariationType vt = mapNameToVariation(name);
            if (vt != null) {
                opts.functions.put(vt, weight);
            }
        }
    }

    private static VariationType mapNameToVariation(String name) {
        switch (name) {
            case "linear":
            case "lin":
            {
                return VariationType.LINEAR;
            }
            case "sinusoidal":
            case "sinus":
            case "sin":
            {
                return VariationType.SINUSOIDAL;
            }
            case "spherical":
            case "sphere":
            case "sph":
            {
                return VariationType.SPHERICAL;
            }
            case "swirl":
            {
                return VariationType.SWIRL;
            }
            default:
            {
                return null;
            }
        }
    }
}
