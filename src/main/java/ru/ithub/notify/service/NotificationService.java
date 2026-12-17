package ru.ithub.notify.service;

import ru.ithub.notify.mail.MailSender;
import ru.ithub.notify.model.DisciplineResult;
import ru.ithub.notify.model.Notification;
import ru.ithub.notify.model.ParentContact;
import ru.ithub.notify.model.Student;
import ru.ithub.notify.parser.ContactsParser;
import ru.ithub.notify.parser.DebtParser;
import ru.ithub.notify.parser.ExcelPaths;
import ru.ithub.notify.parser.PerformanceParser;
import ru.ithub.notify.pdf.PdfGenerator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Главный сценарий: Excel → список уведомлений → PDF → письмо.
 */
public class NotificationService {

    private final PerformanceParser performanceParser = new PerformanceParser();
    private final DebtParser debtParser = new DebtParser();
    private final ContactsParser contactsParser = new ContactsParser();
    private final PdfGenerator pdfGenerator = new PdfGenerator();
    private final MailSender mailSender = new MailSender();

    private List<Notification> cache = new ArrayList<>();

    /** Старый запуск из консоли (без браузера). */
    public void run() {
        List<Notification> list = loadNotifications();
        Path outDir = Path.of("out");
        for (Notification n : list) {
            Path pdf = pdfGenerator.generate(n, outDir);
            mailSender.send(n, pdf);
        }
        AppLog.add("Консольный прогон: " + list.size() + " уведомлений");
    }

    public Map<String, Object> status() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("performance", Files.exists(ExcelPaths.PERFORMANCE));
        map.put("debt", Files.exists(ExcelPaths.DEBT));
        map.put("contacts", Files.exists(ExcelPaths.CONTACTS));
        map.put("samplePdf", Files.exists(ExcelPaths.SAMPLE_PDF));
        map.put("loaded", cache.size());
        return map;
    }

    public List<Notification> loadNotifications() {
        AppLog.add("Читаем Excel из data/…");

        Map<String, List<DisciplineResult>> debts = debtParser.parse(ExcelPaths.DEBT);
        Map<String, List<DisciplineResult>> performance = performanceParser.parse(ExcelPaths.PERFORMANCE);
        Map<String, ParentContact> contacts = contactsParser.parse(ExcelPaths.CONTACTS);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        List<Notification> list = new ArrayList<>();

        for (Map.Entry<String, List<DisciplineResult>> entry : debts.entrySet()) {
            String key = entry.getKey();
            Student student = DebtParser.studentFromKey(key);

            List<DisciplineResult> merged = new ArrayList<>();
            for (DisciplineResult debtRow : entry.getValue()) {
                DisciplineResult row = copyDebt(debtRow);
                fillPointsFromPerformance(row, performance.get(key));
                // в демо показываем дисциплины с долгом или любые из debt-файла
                merged.add(row);
            }

            Notification n = new Notification();
            n.setStudent(student);
            n.setDisciplines(merged);
            n.setReportDate(today);

            ParentContact contact = contacts.get(key);
            if (contact == null) {
                contact = contacts.get(student.getFullName());
            }
            n.setContact(contact);

            list.add(n);
        }

        cache = list;
        AppLog.add("Загружено студентов: " + list.size());
        return list;
    }

    public List<Notification> getCachedOrLoad() {
        if (cache.isEmpty()) {
            return loadNotifications();
        }
        return cache;
    }

    public Notification findByKey(String key) {
        for (Notification n : getCachedOrLoad()) {
            if (PerformanceParser.key(n.getStudent()).equals(key)) {
                return n;
            }
        }
        return null;
    }

    public Path generatePdf(String key) {
        Notification n = findByKey(key);
        if (n == null) {
            throw new IllegalArgumentException("Студент не найден: " + key);
        }
        Path pdf = pdfGenerator.generate(n, Path.of("out"));
        AppLog.add("PDF: " + pdf.getFileName());
        return pdf;
    }

    public List<Path> generateAllPdf() {
        List<Path> paths = new ArrayList<>();
        for (Notification n : getCachedOrLoad()) {
            paths.add(pdfGenerator.generate(n, Path.of("out")));
        }
        AppLog.add("Сгенерировано PDF: " + paths.size());
        return paths;
    }

    public MailSender.SendResult sendOne(String key) {
        Notification n = findByKey(key);
        if (n == null) {
            return new MailSender.SendResult(false, "Студент не найден");
        }
        Path pdf = Path.of("out", safeName(n.getStudent().getFullName()) + ".pdf");
        if (!Files.exists(pdf)) {
            pdf = pdfGenerator.generate(n, Path.of("out"));
        }
        MailSender.SendResult result = mailSender.send(n, pdf);
        AppLog.add(result.message);
        return result;
    }

    public List<String> listPdfFiles() {
        Path out = Path.of("out");
        List<String> names = new ArrayList<>();
        if (!Files.isDirectory(out)) {
            return names;
        }
        try (var stream = Files.list(out)) {
            stream.filter(p -> p.getFileName().toString().toLowerCase().endsWith(".pdf"))
                    .sorted()
                    .forEach(p -> names.add(p.getFileName().toString()));
        } catch (Exception ignored) {
        }
        return names;
    }

    private DisciplineResult copyDebt(DisciplineResult src) {
        DisciplineResult d = new DisciplineResult();
        d.setDisciplineCode(src.getDisciplineCode());
        d.setDisciplineName(src.getDisciplineName());
        d.setStartedControlPoints(src.getStartedControlPoints());
        d.setPassedControlPoints(src.getPassedControlPoints());
        d.setWaitingControlPoints(src.getWaitingControlPoints());
        d.setDebtControlPoints(src.getDebtControlPoints());
        return d;
    }

    private void fillPointsFromPerformance(DisciplineResult target, List<DisciplineResult> perfRows) {
        if (perfRows == null) {
            return;
        }
        for (DisciplineResult p : perfRows) {
            boolean sameCode = target.getDisciplineCode() != null
                    && target.getDisciplineCode().equals(p.getDisciplineCode());
            boolean sameName = target.getDisciplineName() != null
                    && target.getDisciplineName().equalsIgnoreCase(p.getDisciplineName());
            if (sameCode || sameName) {
                target.setAvailablePoints(p.getAvailablePoints());
                target.setEarnedPoints(p.getEarnedPoints());
                return;
            }
        }
    }

    private String safeName(String fullName) {
        return fullName.replace(' ', '_').replaceAll("[\\\\/:*?\"<>|]", "");
    }
}
