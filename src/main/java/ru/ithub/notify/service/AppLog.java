package ru.ithub.notify.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Короткий журнал действий для показа на фронтенде. */
public final class AppLog {

    private static final List<String> LINES = Collections.synchronizedList(new ArrayList<>());
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private AppLog() {
    }

    public static void add(String text) {
        String line = LocalTime.now().format(FMT) + " — " + text;
        LINES.add(0, line);
        if (LINES.size() > 80) {
            LINES.remove(LINES.size() - 1);
        }
        System.out.println("[LOG] " + line);
    }

    public static List<String> recent() {
        synchronized (LINES) {
            return new ArrayList<>(LINES);
        }
    }

    public static void clear() {
        LINES.clear();
    }
}
