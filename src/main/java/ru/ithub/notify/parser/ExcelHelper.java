package ru.ithub.notify.parser;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Общие мелкие штуки для чтения xlsx через Apache POI.
 * Объяснение: открываем книгу → берём первый лист → читаем строки как текст.
 */
public final class ExcelHelper {

    private static final DataFormatter FORMATTER = new DataFormatter();

    private ExcelHelper() {
    }

    public static List<List<String>> readSheet(Path file) {
        List<List<String>> rows = new ArrayList<>();
        try (InputStream in = Files.newInputStream(file);
             Workbook workbook = new XSSFWorkbook(in)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                List<String> cells = new ArrayList<>();
                int last = row.getLastCellNum();
                if (last < 0) {
                    continue;
                }
                for (int i = 0; i < last; i++) {
                    Cell cell = row.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    cells.add(cell == null ? "" : FORMATTER.formatCellValue(cell).trim());
                }
                // пропускаем совсем пустые строки
                boolean empty = true;
                for (String c : cells) {
                    if (!c.isBlank()) {
                        empty = false;
                        break;
                    }
                }
                if (!empty) {
                    rows.add(cells);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось прочитать Excel: " + file + " — " + e.getMessage(), e);
        }
        return rows;
    }

    public static String cell(List<String> row, int index) {
        if (index < 0 || index >= row.size()) {
            return "";
        }
        return row.get(index) == null ? "" : row.get(index).trim();
    }

    public static int cellInt(List<String> row, int index) {
        String raw = cell(row, index).replace("%", "").replace(",", ".").trim();
        if (raw.isEmpty()) {
            return 0;
        }
        try {
            return (int) Math.round(Double.parseDouble(raw));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
