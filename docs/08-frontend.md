# Фронтенд (как объяснить)

## Что это

Простая веб-страница, чтобы **показать весь сценарий** без консоли:

1. Загрузить Excel  
2. Посмотреть студентов и долги  
3. Сделать PDF  
4. «Отправить» письмо (DEMO → `out/mail-log.txt`)

## Как устроено (просто)

```
Браузер (HTML/CSS/JS)
    ↓ fetch /api/...
Java WebServer (JDK HttpServer)
    ↓
NotificationService → парсеры / PDF / mail
```

Файлы фронта: `src/main/resources/web/`  
`index.html` — разметка  
`style.css` — стили  
`app.js` — кнопки и запросы  

Сервер: класс `ru.ithub.notify.web.WebServer`

## Как запустить

1. IDEA → Run `Main`  
2. Браузер → http://localhost:8080  
3. Working directory = корень проекта (где папка `data/`)

## API (для защиты)

| Метод | URL | Что делает |
|---|---|---|
| GET | `/api/status` | Есть ли файлы в data/ |
| POST | `/api/reload` | Перечитать Excel |
| GET | `/api/students` | Список студентов |
| GET | `/api/students/{key}` | Карточка + таблица дисциплин |
| POST | `/api/generate` | Все PDF |
| POST | `/api/generate/{key}` | Один PDF |
| POST | `/api/send/{key}` | DEMO-письмо |
| GET | `/files/{name}.pdf` | Открыть PDF |

`key` = `ФИО|группа`, в URL кодируется (`encodeURIComponent`).
