package ru.ithub.notify.parser;

import ru.ithub.notify.model.DisciplineResult;
import ru.ithub.notify.model.Student;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Читает student_control_points_debt-*.xlsx
 *
 * Индексы с 0:
 * 4 группа, 6 код, 7 название,
 * 8–10 ФИО,
 * 13 прошло КТ, 14 зачтено, 15 на проверке, 16 долговые КТ
 */
public class DebtParser {

    public Map<String, List<DisciplineResult>> parse(Path file) {
        List<List<String>> rows = ExcelHelper.readSheet(file);
        Map<String, List<DisciplineResult>> result = new LinkedHashMap<>();

        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            String last = ExcelHelper.cell(row, 8);
            String first = ExcelHelper.cell(row, 9);
            String middle = ExcelHelper.cell(row, 10);
            String group = ExcelHelper.cell(row, 4);
            if (last.isEmpty() || group.isEmpty()) {
                continue;
            }

            DisciplineResult d = new DisciplineResult();
            d.setDisciplineCode(ExcelHelper.cell(row, 6));
            d.setDisciplineName(ExcelHelper.cell(row, 7));
            d.setStartedControlPoints(ExcelHelper.cellInt(row, 13));
            d.setPassedControlPoints(ExcelHelper.cellInt(row, 14));
            d.setWaitingControlPoints(ExcelHelper.cellInt(row, 15));
            d.setDebtControlPoints(ExcelHelper.cellInt(row, 16));

            String key = PerformanceParser.key(last, first, middle, group);
            result.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }

        System.out.println("[DebtParser] студентов: " + result.size());
        return result;
    }

    public static Student studentFromKey(String key) {
        // ключ = "ФИО|группа"
        String[] parts = key.split("\\|", 2);
        String fio = parts[0].trim();
        String group = parts.length > 1 ? parts[1].trim() : "";
        String[] name = fio.split("\\s+");
        String last = name.length > 0 ? name[0] : "";
        String first = name.length > 1 ? name[1] : "";
        String middle = name.length > 2 ? name[2] : "";
        return new Student(last, first, middle, group);
    }
}
