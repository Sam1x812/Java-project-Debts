# Уведомления родителям (Java)

Учебный проект: из Excel колледжа собираем PDF и отправляем заказчику (родителю).

**Роли:** бизнес-аналитик · backend · тестер  
**Открывать в:** IntelliJ IDEA (Maven)

---

## Как открыть в IDEA (1 минута)

1. IntelliJ IDEA → **Open** → выберите папку `UvedomleniyaRoditelyam`  
   (или файл `pom.xml`).
2. Дождитесь импорта Maven (справа всплывёт уведомление Trust Project / Load).
3. JDK 17+: File → Project Structure → SDK.
4. Откройте `src/main/java/ru/ithub/notify/Main.java`.
5. Зелёный треугольник → **Run**.
6. Откройте в браузере: **http://localhost:8080**

На странице: загрузить Excel → список студентов → PDF → отправка (DEMO).

Рабочая папка при запуске = корень проекта (там где `data/` и `pom.xml`).  
Если IDEA ругается на пути — Run → Edit Configurations → Working directory = `$MODULE_DIR$` или путь к этой папке.

Консольный режим без браузера: Program arguments = `console`.

---

## Структура (что где лежит)

```
UvedomleniyaRoditelyam/
├── kanban.html          ← канбан задач
├── README.md
├── pom.xml
├── data/                ← входные Excel + пример PDF
├── docs/                ← ТЗ, анализ, фронт, тесты
├── out/                 ← готовые PDF + mail-log.txt
└── src/main/
    ├── java/...         ← backend + WebServer
    └── resources/web/   ← фронтенд (html/css/js)
```

### docs/ — читайте по ролям

| Файл | Кому |
|---|---|
| `ROLI.md` | Всем — вписать ФИО |
| `01-TZ.md` | БА + всем |
| `02-analiz-dannyh.md` | **БА** (главная «почва») |
| `03-user-stories.md` | БА |
| `04-plan-testirovaniya.md` | **Тестер** |
| `05-cheklist.md` | Тестер |
| `06-kak-vesti-kanban.md` | Всем |
| `bagi.md` | Тестер / Backend |

---

## Что уже сделано

- Чтение трёх Excel (Apache POI)
- Склейка студентов / дисциплин / контактов
- Генерация PDF (OpenPDF)
- DEMO-отправка писем → `out/mail-log.txt`
- Веб-демо на http://localhost:8080

Боевой SMTP можно добавить позже в `MailSender` — для защиты хватает DEMO.

Подробнее про фронт: `docs/08-frontend.md`.

---

## Канбан

Откройте `kanban.html` в Chrome/Edge.  
Карточки таскаются мышкой, роли цветные: БА / Backend / Тестер.

---

## Зависимости (уже в pom.xml)

- Apache POI — Excel  
- OpenPDF — PDF  
- Jakarta Mail — почта  
- JUnit 5 — тесты  

Тест-пример: `src/test/java/.../StudentTest.java` → Run.
