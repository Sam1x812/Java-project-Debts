package ru.ithub.notify.mail;

import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import ru.ithub.notify.model.Notification;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

/**
 * Реальная отправка через SMTP (Gmail).
 * Почта получателя — из Kontakty.xlsx.
 * Логин/пароль — из application.properties.
 */
public class MailSender {

    private final MailConfig config = MailConfig.load();

    public static class SendResult {
        public final boolean ok;
        public final String message;

        public SendResult(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }
    }

    public SendResult send(Notification notification, Path pdfFile) {
        String student = notification.getStudent().getFullName();

        if (notification.getContact() == null
                || notification.getContact().getParentEmail() == null
                || notification.getContact().getParentEmail().isBlank()) {
            String msg = "нет почты в Kontakty для " + student;
            writeLog("FAIL | " + msg);
            return new SendResult(false, msg);
        }

        if (!config.enabled) {
            String msg = "SMTP не настроен. Открой application.properties и вставь пароль приложения Gmail.";
            writeLog("FAIL | " + msg);
            return new SendResult(false, msg);
        }

        String parent = notification.getContact().getParentFullName();
        String to = notification.getContact().getParentEmail().trim();

        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", config.host);
            props.put("mail.smtp.port", config.port);
            props.put("mail.smtp.ssl.trust", config.host);

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(config.username, config.password);
                }
            });

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(config.from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject("Уведомление о результатах обучения: " + student, "UTF-8");

            MimeBodyPart text = new MimeBodyPart();
            text.setText(
                    "Здравствуйте" + (parent == null || parent.isBlank() ? "" : ", " + parent) + "!\n\n"
                            + "Во вложении уведомление о текущих результатах обучения студента:\n"
                            + student + "\n\n"
                            + "С уважением,\nIThub Нижний Новгород",
                    "UTF-8");

            MimeBodyPart attach = new MimeBodyPart();
            attach.setDataHandler(new DataHandler(new FileDataSource(pdfFile.toFile())));
            attach.setFileName(pdfFile.getFileName().toString());

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(text);
            multipart.addBodyPart(attach);
            message.setContent(multipart);

            Transport.send(message);

            String line = "ОТПРАВЛЕНО | студент=" + student + " | кому=" + to + " | файл=" + pdfFile.getFileName();
            writeLog(line);
            return new SendResult(true, "письмо ушло на " + to);
        } catch (Exception e) {
            String msg = "ошибка SMTP: " + e.getMessage();
            writeLog("FAIL | " + msg);
            e.printStackTrace();
            return new SendResult(false, msg);
        }
    }

    private void writeLog(String text) {
        try {
            String line = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))
                    + " | " + text;
            Path log = Path.of("out", "mail-log.txt");
            Files.createDirectories(log.getParent());
            Files.writeString(log, line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            System.out.println("[MailSender] " + line);
        } catch (Exception e) {
            System.out.println("[MailSender] " + e.getMessage());
        }
    }
}
