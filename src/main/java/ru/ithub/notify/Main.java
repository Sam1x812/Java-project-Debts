package ru.ithub.notify;

import ru.ithub.notify.service.NotificationService;
import ru.ithub.notify.web.WebServer;

/**
 * Точка входа.
 *
 * По умолчанию поднимает веб-интерфейс: http://localhost:8080
 * Для старого консольного режима: Run Configuration → Program arguments → console
 */
public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "console".equalsIgnoreCase(args[0])) {
            System.out.println("=== Режим консоли ===");
            new NotificationService().run();
            return;
        }

        System.out.println("=== Уведомления родителям — веб-демо ===");
        System.out.println("Папка data/ должна быть рядом с запуском (корень проекта).");
        new WebServer().start();
        // сервер работает, пока не остановите Run в IDEA
    }
}
