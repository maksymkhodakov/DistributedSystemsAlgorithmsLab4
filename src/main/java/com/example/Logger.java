package com.example;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class Logger {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private Logger() {}

    public static synchronized void log(int id, String msg) {
        System.out.println("[" + LocalTime.now().format(FMT) + "] P" + id + " | " + msg);
    }

    public static synchronized void info(String msg) {
        System.out.println("[" + LocalTime.now().format(FMT) + "] " + msg);
    }
}
