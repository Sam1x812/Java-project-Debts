package ru.ithub.notify.mail;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Читает SMTP из application.properties
 * (сначала из корня проекта, потом из resources).
 */
public class MailConfig {

    public final String host;
    public final String port;
    public final String username;
    public final String password;
    public final String from;
    public final boolean enabled;

    private MailConfig(String host, String port, String username, String password, String from, boolean enabled) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.from = from;
        this.enabled = enabled;
    }

    public static MailConfig load() {
        Properties p = new Properties();

        Path local = Path.of("application.properties");
        if (Files.exists(local)) {
            try (InputStream in = Files.newInputStream(local)) {
                p.load(in);
            } catch (Exception e) {
                System.out.println("[MailConfig] не прочитался application.properties: " + e.getMessage());
            }
        } else {
            try (InputStream in = MailConfig.class.getResourceAsStream("/application.properties")) {
                if (in != null) {
                    p.load(in);
                }
            } catch (Exception e) {
                System.out.println("[MailConfig] resources: " + e.getMessage());
            }
        }

        String user = p.getProperty("mail.smtp.username", "").trim();
        String pass = p.getProperty("mail.smtp.password", "").trim();
        String host = p.getProperty("mail.smtp.host", "smtp.gmail.com").trim();
        String port = p.getProperty("mail.smtp.port", "587").trim();
        String from = p.getProperty("mail.from", user).trim();
        boolean enabled = !user.isEmpty() && !pass.isEmpty()
                && !pass.equals("СЮДА_ПАРОЛЬ_ПРИЛОЖЕНИЯ");

        return new MailConfig(host, port, user, pass, from, enabled);
    }
}
