# Уведомления родителям

Учебный Java-проект (3 курс, IThub): берём выгрузки LXP из Excel, собираем по каждому студенту PDF с долгами по КТ и отправляем письмо заказчику (родителю).

Веб-интерфейс в стиле LXP: **http://localhost:8080**

---

## Что делает программа

1. Читает три Excel из папки `data/`:
   - успеваемость;
   - долги по контрольным точкам;
   - контакты заказчиков.
2. Склеивает данные по ключу **ФИО + группа**.
3. Показывает список студентов в браузере.
4. По кнопке делает PDF и (при настройке SMTP) шлёт письмо с вложением.

Без почты письмо пишется в `out/mail-log.txt` (DEMO-режим).

---

## Как запустить

1. IntelliJ IDEA → **Open** → папка проекта (или `pom.xml`).
2. JDK **17+**, Maven подтянется сам.
3. Run → `src/main/java/ru/ithub/notify/Main.java`.
4. Браузер: **http://localhost:8080**

Working directory = корень проекта (рядом должны быть `data/` и `pom.xml`).

Консоль без веба: Program arguments = `console`.

SMTP (по желанию): файл `application.properties` в корне (в git не кладём пароли).

---

## Как это работает (общая схема)

```
Браузер (HTML/CSS/JS)
        │  fetch /api/...
        ▼
WebServer (JDK HttpServer, порт 8080)
        │
        ▼
NotificationService  →  парсеры Excel  →  PdfGenerator  →  MailSender
        │
        ▼
data/*.xlsx          out/*.pdf          out/mail-log.txt
```

Фронт ничего сам не считает: только вызывает API и рисует ответ. Вся логика — на Java.

---

## За что отвечает каждый файл (как на защите)

### Точка входа и веб

| Файл | Зачем |
|---|---|
| `Main.java` | Старт: либо веб на 8080, либо `console` |
| `web/WebServer.java` | HTTP-сервер: статика + все `/api/...` |
| `web/JsonUtil.java` | Сборка простых JSON-ответов без библиотек |

### Бизнес-логика

| Файл | Зачем |
|---|---|
| `service/NotificationService.java` | Главный сценарий: загрузить, склеить, PDF, отправка |
| `service/AppLog.java` | Короткий журнал действий сервера |

### Excel

| Файл | Зачем |
|---|---|
| `parser/ExcelPaths.java` | Пути к файлам в `data/` |
| `parser/ExcelHelper.java` | Общие штуки для POI (ячейки, строки) |
| `parser/PerformanceParser.java` | Успеваемость |
| `parser/DebtParser.java` | Долги по КТ |
| `parser/ContactsParser.java` | ФИО заказчика и почта |

### Модели

| Файл | Зачем |
|---|---|
| `model/Student.java` | Студент |
| `model/DisciplineResult.java` | Одна дисциплина / КТ |
| `model/ParentContact.java` | Контакт заказчика |
| `model/Notification.java` | Готовый пакет «студент + дисциплины + контакты» |

### PDF и почта

| Файл | Зачем |
|---|---|
| `pdf/PdfGenerator.java` | Создание PDF (OpenPDF) |
| `mail/MailConfig.java` | Чтение SMTP из `application.properties` |
| `mail/MailSender.java` | Отправка письма или DEMO в лог |

### Фронтенд (`src/main/resources/web/`)

| Файл | Зачем |
|---|---|
| `index.html` | Разметка: шапка LXP, список студентов, PDF, загрузка Excel |
| `style.css` | Стили под LXP |
| `app.js` | Весь UI: `fetch` к API, таблицы, кнопки PDF / Отправить |
| `logo-lxp.svg` | Логотип |

### Данные и выход

| Папка / файл | Зачем |
|---|---|
| `data/` | Входные `.xlsx` |
| `out/` | Готовые PDF и `mail-log.txt` |
| `pom.xml` | Maven: POI, OpenPDF, Jakarta Mail, JUnit |
| `docs/` | ТЗ, анализ, тесты, роли |

---

## Взаимодействие API ↔ веб

Браузер грузит `index.html` / `style.css` / `app.js` с того же сервера (`GET /`, статика).  
Дальше `app.js` ходит только в JSON API.

| Метод | URL | Кто вызывает | Что делает |
|---|---|---|---|
| `GET` | `/api/status` | при старте / проверке | Есть ли файлы в `data/`, сколько загружено |
| `POST` | `/api/reload` | после загрузки Excel / обновления | Перечитать Excel в память |
| `GET` | `/api/students` | список справа | Массив студентов (ФИО, группа, долг, заказчик, почта) |
| `GET` | `/api/students/{key}` | клик по строке | Детали одного студента + дисциплины (`key` = ФИО\|группа, URL-encoded) |
| `POST` | `/api/generate/{key}` | кнопка **PDF** | Сделать PDF одного студента → `out/` |
| `POST` | `/api/generate` | массовая генерация | PDF по всем |
| `POST` | `/api/send/{key}` | кнопка **Отправить** | PDF (если нужно) + письмо заказчику / DEMO-лог |
| `GET` | `/api/pdfs` | вкладка PDF | Список файлов в `out/` |
| `GET` | `/files/{имя.pdf}` | ссылка в списке PDF | Скачать / открыть файл |
| `POST` | `/api/upload/performance` | вкладка «Загрузка Excel» | Заменить файл успеваемости |
| `POST` | `/api/upload/debt` | то же | Заменить файл долгов |
| `POST` | `/api/upload/contacts` | то же | Заменить контакты |
| `GET` | `/api/log` | (служебно) | Последние строки журнала сервера |

Тело upload: сырые байты `.xlsx`, заголовок `X-Filename` (имя файла).

Пример с фронта (`app.js`):

```js
// список
const students = await fetch("/api/students").then(r => r.json());

// детали
const detail = await fetch("/api/students/" + encodeURIComponent(key)).then(r => r.json());

// PDF
await fetch("/api/generate/" + encodeURIComponent(key), { method: "POST" });

// письмо
await fetch("/api/send/" + encodeURIComponent(key), { method: "POST" });
```

---

## Сценарий в интерфейсе

1. **Загрузка Excel** — положить/заменить три таблицы (или уже лежат в `data/`).
2. **Студенты** — слева карточка (PDF / Отправить), справа список; клик по строке открывает детали.
3. **PDF** — готовые файлы из `out/`.

---

## Зависимости

- Apache POI — Excel  
- OpenPDF — PDF  
- Jakarta Mail — почта  
- JUnit 5 — тест `StudentTest.java`

Подробные доки по ролям: папка `docs/`. Канбан: `kanban.html`.
