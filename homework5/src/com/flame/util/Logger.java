package com.flame.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void info(String msg) {
        System.out.println(format("INFO", msg));
    }

    public static void warning(String msg) {
        System.out.println(format("WARN", msg));
    }

    public static void error(String msg) {
        System.err.println(format("ERROR", msg));
    }

    public static void infoProgress(int percent, String stage) {
        System.out.println(format("PROG", percent + "% - " + stage));
    }

    private static String format(String level, String msg) {
        String time = LocalDateTime.now().format(FMT);
        return String.format("[%s] %s %s - %s", level, time, "-", msg);
    }
}
