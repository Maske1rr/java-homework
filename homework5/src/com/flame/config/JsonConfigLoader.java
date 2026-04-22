package com.flame.config;

import com.flame.flame.AffineTransform;
import com.flame.flame.VariationType;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class JsonConfigLoader {
    public static Config loadFromFile(String path) throws IOException {
        File f = new File(path);
        if (!f.exists()) {
            throw new IOException("Config file not found: " + path);
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        String text = sb.toString();
        return parse(text);
    }

    private static Config parse(String json) {
        Config cfg = new Config();
        String clean = json.replaceAll("\\s+", " ");

        tryExtractInt(clean, "width").ifPresent(v -> cfg.width = v);
        tryExtractInt(clean, "height").ifPresent(v -> cfg.height = v);
        tryExtractLong(clean, "iteration_count").ifPresent(v -> cfg.iterationCount = v);
        tryExtractString(clean, "output_path").ifPresent(v -> cfg.outputPath = v);
        tryExtractInt(clean, "threads").ifPresent(v -> cfg.threads = v);
        tryExtractLong(clean, "seed").ifPresent(v -> cfg.seed = v);

        int idx = clean.indexOf("\"functions\"");
        if (idx >= 0) {
            int start = clean.indexOf('[', idx);
            int end = start < 0 ? -1 : findMatchingBracket(clean, start);
            if (start >= 0 && end > start) {
                String arr = clean.substring(start+1, end);
                String[] items = arr.split("\\},");
                for (String it : items) {
                    String name = extractString(it, "name");
                    java.util.OptionalDouble weightOpt = tryExtractDouble(it, "weight");
                    if (name != null && weightOpt.isPresent()) {
                        double weight = weightOpt.getAsDouble();
                        VariationType vt = mapNameToVariation(name.toLowerCase());
                        if (vt != null) cfg.variations.put(vt, weight);
                    }
                }
            }
        }

        idx = clean.indexOf("\"affine_params\"");
        if (idx >= 0) {
            int start = clean.indexOf('[', idx);
            int end = start < 0 ? -1 : findMatchingBracket(clean, start);
            if (start >= 0 && end > start) {
                String arr = clean.substring(start+1, end);
                String[] items = arr.split("\\},");
                for (String it : items) {
                    OptionalDouble oa = tryExtractDouble(it, "a");
                    OptionalDouble ob = tryExtractDouble(it, "b");
                    OptionalDouble oc = tryExtractDouble(it, "c");
                    OptionalDouble od = tryExtractDouble(it, "d");
                    OptionalDouble oe = tryExtractDouble(it, "e");
                    OptionalDouble of = tryExtractDouble(it, "f");
                    if (oa.isPresent() && ob.isPresent() && oc.isPresent() && od.isPresent() && oe.isPresent() && of.isPresent()) {
                        cfg.affineParams.add(new AffineTransform(oa.getAsDouble(), ob.getAsDouble(), oc.getAsDouble(), od.getAsDouble(), oe.getAsDouble(), of.getAsDouble()));
                    } else {
                        String[] nums = it.replaceAll("[^0-9eE+\\-.,]", " ").trim().split("\\s+");
                        if (nums.length >= 6) {
                            try {
                                double a = Double.parseDouble(nums[0]);
                                double b = Double.parseDouble(nums[1]);
                                double c = Double.parseDouble(nums[2]);
                                double d = Double.parseDouble(nums[3]);
                                double e = Double.parseDouble(nums[4]);
                                double f = Double.parseDouble(nums[5]);
                                cfg.affineParams.add(new AffineTransform(a, b, c, d, e, f));
                            } catch (Exception ex) {
                            }
                        }
                    }
                }
            }
        }

        return cfg;
    }

    private static int findMatchingBracket(String s, int start) {
        int depth = 0;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '[') {
                depth++;
            } else if (c == ']') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static Optional<Integer> tryExtractInt(String json, String key) {
        String v = extractPrimitive(json, key);
        if (v == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(v));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static Optional<Long> tryExtractLong(String json, String key) {
        String v = extractPrimitive(json, key);
        if (v == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(v));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static OptionalDouble tryExtractDouble(String json, String key) {
        String v = extractPrimitiveDouble(json, key);
        if (v == null) {
            return OptionalDouble.empty();
        }
        try {
            return OptionalDouble.of(Double.parseDouble(v));
        } catch (NumberFormatException e) {
            return OptionalDouble.empty();
        }
    }

    private static Optional<Double> tryExtractDoubleObj(String json, String key) {
        String v = extractPrimitiveDouble(json, key);
        if (v == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Double.parseDouble(v));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static Optional<String> tryExtractString(String json, String key) {
        String v = extractString(json, key);
        return Optional.ofNullable(v);
    }

    private static String extractPrimitive(String json, String key) {
        String pattern = "\"" + key + "\"\s*:\s*";
        int idx = json.indexOf(pattern);
        if (idx < 0) {
            return null;
        }
        int start = idx + pattern.length();
        StringBuilder sb = new StringBuilder();
        while (start < json.length()) {
            char c = json.charAt(start);
            if ((c >= '0' && c <= '9') || c == '-') {
                sb.append(c);
                start++;
            } else {
                break;
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static String extractPrimitiveDouble(String json, String key) {
        String pattern = "\"" + key + "\"\s*:\s*";
        int idx = json.indexOf(pattern);
        if (idx < 0) {
            return null;
        }
        int start = idx + pattern.length();
        StringBuilder sb = new StringBuilder();
        while (start < json.length()) {
            char c = json.charAt(start);
            if ((c >= '0' && c <= '9') || c == '-' || c == '.' || c == 'e' || c == 'E' || c == '+') {
                sb.append(c);
                start++;
            } else {
                break;
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private static String extractString(String json, String key) {
        String pattern = "\"" + key + "\"\s*:\s*\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) {
            return null;
        }
        int start = idx + pattern.length();
        int end = json.indexOf('"', start);
        if (end < 0) {
            return null;
        }
        return json.substring(start, end);
    }

    private static VariationType mapNameToVariation(String name) {
        switch (name.toLowerCase()) {
            case "linear": return VariationType.LINEAR;
            case "sinusoidal": case "sinus": case "sin": return VariationType.SINUSOIDAL;
            case "spherical": case "sphere": return VariationType.SPHERICAL;
            case "swirl": return VariationType.SWIRL;
            default: return null;
        }
    }
}
