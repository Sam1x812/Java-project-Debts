package ru.ithub.notify.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import ru.ithub.notify.model.DisciplineResult;
import ru.ithub.notify.model.Notification;

import java.awt.Color;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Делает простой PDF по смыслу образца.
 * Шрифт: Times New Roman из Windows (кириллица).
 */
public class PdfGenerator {

    public Path generate(Notification notification, Path outDir) {
        try {
            Files.createDirectories(outDir);
            String fileName = safeName(notification.getStudent().getFullName()) + ".pdf";
            Path out = outDir.resolve(fileName);

            BaseFont base = loadBaseFont();
            Font title = new Font(base, 14, Font.BOLD);
            Font normal = new Font(base, 11, Font.NORMAL);
            Font small = new Font(base, 9, Font.NORMAL);
            Font header = new Font(base, 9, Font.BOLD);

            try (OutputStream os = Files.newOutputStream(out)) {
                Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
                PdfWriter.getInstance(doc, os);
                doc.open();

                Paragraph org = new Paragraph(
                        "АНО ПО «Академия информационных технологий\n"
                                + "«Информационно–технологический хаб (центр) Нижний Новгород»\n"
                                + "ул. Республиканская, д. 43, к. 1, пом. П12\n"
                                + "ОГРН: 1245200016742, ИНН: 5262395732",
                        small);
                org.setAlignment(Element.ALIGN_CENTER);
                doc.add(org);
                doc.add(new Paragraph(" "));

                Paragraph h = new Paragraph("Уведомление о текущих результатах обучения", title);
                h.setAlignment(Element.ALIGN_CENTER);
                doc.add(h);

                String year = "2026-2027 учебного года";
                Paragraph y = new Paragraph(year, normal);
                y.setAlignment(Element.ALIGN_CENTER);
                doc.add(y);

                String date = notification.getReportDate() != null
                        ? notification.getReportDate()
                        : LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                Paragraph d = new Paragraph(date, normal);
                d.setAlignment(Element.ALIGN_CENTER);
                doc.add(d);
                doc.add(new Paragraph(" "));

                doc.add(new Paragraph("ФИО студента: " + notification.getStudent().getFullName(), normal));
                doc.add(new Paragraph("Группа: " + notification.getStudent().getGroup(), normal));
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph("Уважаемые родители (законные представители)!", normal));
                doc.add(new Paragraph(
                        "Информируем вас о текущих результатах освоения образовательной программы "
                                + "студентом по состоянию на " + date + ".",
                        normal));
                doc.add(new Paragraph(
                        "Ниже представлена информация о выполнении контрольных точек (КТ) "
                                + "и количестве набранных баллов по учебным дисциплинам.",
                        normal));
                doc.add(new Paragraph(" "));

                PdfPTable table = new PdfPTable(new float[]{3.2f, 1f, 1f, 1f, 1f, 1.2f, 1.2f});
                table.setWidthPercentage(100);
                addHeader(table, header, "Дисциплина", "Прошло КТ", "Зачтено КТ",
                        "На проверке", "Долговые КТ", "Доступно баллов", "Набрано баллов");

                for (DisciplineResult disc : notification.getDisciplines()) {
                    addCell(table, small, disc.getDisciplineName());
                    addCell(table, small, String.valueOf(disc.getStartedControlPoints()));
                    addCell(table, small, String.valueOf(disc.getPassedControlPoints()));
                    addCell(table, small, String.valueOf(disc.getWaitingControlPoints()));
                    addCell(table, small, String.valueOf(disc.getDebtControlPoints()));
                    addCell(table, small, String.valueOf(disc.getAvailablePoints()));
                    addCell(table, small, String.valueOf(disc.getEarnedPoints()));
                }
                doc.add(table);
                doc.add(new Paragraph(" "));

                doc.add(new Paragraph("Обращаем ваше внимание на условия успешного завершения семестра.", normal));
                doc.add(new Paragraph(
                        "Для получения положительной итоговой оценки по каждой дисциплине "
                                + "студенту необходимо одновременно выполнить два условия:",
                        normal));
                doc.add(new Paragraph("1. Набрать не менее 50 баллов из 100 возможных.", normal));
                doc.add(new Paragraph(
                        "2. Выполнить не менее чем за 50% контрольных точек (КТ), "
                                + "предусмотренных по дисциплине.",
                        normal));
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph(
                        "С 30 ноября по 6 декабря 2026 года в колледже пройдёт долговая неделя. "
                                + "В этот период студент сможет сдать ранее не выполненные контрольные точки. "
                                + "При сдаче таких работ максимальный балл за каждую КТ снижается на 20%.",
                        normal));
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph(
                        "Просим вас обратить внимание на текущие результаты обучения студента.",
                        normal));
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph("С уважением,", normal));
                doc.add(new Paragraph("заместитель директора А.Т. Богданова", normal));

                doc.close();
            }

            System.out.println("[PdfGenerator] создан: " + out);
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка PDF: " + e.getMessage(), e);
        }
    }

    private BaseFont loadBaseFont() throws Exception {
        Path[] candidates = {
                Path.of("C:/Windows/Fonts/times.ttf"),
                Path.of("C:/Windows/Fonts/timesnr.ttf"),
                Path.of("C:/Windows/Fonts/arial.ttf")
        };
        for (Path p : candidates) {
            if (Files.exists(p)) {
                return BaseFont.createFont(p.toString(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            }
        }
        // запасной вариант без кириллицы — лучше найти times.ttf
        return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
    }

    private void addHeader(PdfPTable table, Font font, String... titles) {
        for (String t : titles) {
            PdfPCell cell = new PdfPCell(new Phrase(t, font));
            cell.setBackgroundColor(new Color(230, 230, 230));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(4);
            table.addCell(cell);
        }
    }

    private void addCell(PdfPTable table, Font font, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text == null ? "" : text, font));
        cell.setPadding(4);
        table.addCell(cell);
    }

    private String safeName(String fullName) {
        return fullName.replace(' ', '_').replaceAll("[\\\\/:*?\"<>|]", "");
    }
}
