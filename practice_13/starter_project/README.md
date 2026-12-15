# Практическая работа №13 — Модель времени (java.time) и система бронирования без конфликтов

- **Студент:** Суслов Михаил Дмитриевич (ЭФБО-12-25, зачётная книжка 25T1010)
- **Вариант:** 10
- **Дата:** 10.12.2026
- **Репозиторий:** https://github.com/foidkiller993/business_practices.git

## Реализация варианта
- **Часть А:** Минимальная длительность бронирования снижена с 15 до 5 минут
- **Часть Б:** `Optional<LocalDateTime> addNextFreeSlot(String room, LocalDateTime from, Duration length)`

## Сборка и запуск (JDK 21 / 25)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr10.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr10.SelfCheck --interactive
```
