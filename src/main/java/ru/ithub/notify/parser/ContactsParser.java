package ru.ithub.notify.parser;

import ru.ithub.notify.model.ParentContact;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Читает Kontakty.xlsx
 * 0 ФИО студента, 1 группа, 2 ФИО заказчика, 3 почта
 */
public class ContactsParser {

    public Map<String, ParentContact> parse(Path file) {
        List<List<String>> rows = ExcelHelper.readSheet(file);
        Map<String, ParentContact> result = new LinkedHashMap<>();

        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            String studentFio = ExcelHelper.cell(row, 0);
            String group = ExcelHelper.cell(row, 1);
            if (studentFio.isEmpty()) {
                continue;
            }

            ParentContact contact = new ParentContact();
            contact.setStudentFullName(studentFio);
            contact.setGroup(group);
            contact.setParentFullName(ExcelHelper.cell(row, 2));
            contact.setParentEmail(ExcelHelper.cell(row, 3));

            String key = studentFio.trim() + "|" + group;
            result.put(key, contact);
            result.putIfAbsent(studentFio.trim(), contact);
        }

        System.out.println("[ContactsParser] контактов: " + result.size());
        return result;
    }
}
