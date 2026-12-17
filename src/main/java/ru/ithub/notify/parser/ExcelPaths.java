package ru.ithub.notify.parser;

import java.nio.file.Path;

/**
 * Пути к входным файлам.
 * Все файлы лежат в папке data/ в корне проекта.
 */
public final class ExcelPaths {

    public static final Path DATA_DIR = Path.of("data");

    public static final Path PERFORMANCE =
            DATA_DIR.resolve("academic_performance-14_12_26_11-26.xlsx");

    public static final Path DEBT =
            DATA_DIR.resolve("student_control_points_debt-14_12_26_11-26 (1).xlsx");

    public static final Path CONTACTS =
            DATA_DIR.resolve("Kontakty.xlsx");

    public static final Path SAMPLE_PDF =
            DATA_DIR.resolve("Пример уведомления.pdf");

    private ExcelPaths() {
    }
}
