package ru.ithub.notify.parser;

import ru.ithub.notify.model.DisciplineResult;
import ru.ithub.notify.model.Student;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Читает academic_performance-*.xlsx
 * Берём ФИО, группу, дисциплину, доступные и набранные баллы.
 *
 * Индексы колонок с 0:
 * 3–5 ФИО, 7 группа, 8 код, 9 название, 15 доступно баллов, 16 набрано баллов
 */
public class PerformanceParser {

    public Map<String, List<DisciplineResult>> parse(Path file) {
        List<List<String>> rows = ExcelHelper.readSheet(file);
        Map<String, List<DisciplineResult>> result = new LinkedHashMap<>();

        // строка 0 — заголовки, данные со строки 1
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            String last = ExcelHelper.cell(row, 3);
            String first = ExcelHelper.cell(row, 4);
            String middle = ExcelHelper.cell(row, 5);
            String group = ExcelHelper.cell(row, 7);
            if (last.isEmpty() || group.isEmpty()) {
                continue;
            }

            DisciplineResult d = new DisciplineResult();
            d.setDisciplineCode(ExcelHelper.cell(row, 8));
            d.setDisciplineName(ExcelHelper.cell(row, 9));
            d.setAvailablePoints(ExcelHelper.cellInt(row, 15));
            d.setEarnedPoints(ExcelHelper.cellInt(row, 16));

            String key = key(last, first, middle, group);
            result.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }

        System.out.println("[PerformanceParser] студентов: " + result.size());
        return result;
    }

    public static String key(Student student) {
        return student.getFullName() + "|" + student.getGroup();
    }

    public static String key(String last, String first, String middle, String group) {
        return (last + " " + first + " " + middle).trim() + "|" + group;
    }
}
