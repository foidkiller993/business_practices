# Практическая работа №16 — Многопоточная пакетная обработка документов (ExecutorService, Callable, Future)

- **Студент:** Суслов Михаил Дмитриевич (ЭФБО-12-25, зачётная книжка 25T1010)
- **Вариант:** 10
- **Дата:** 10.12.2026
- **Репозиторий:** https://github.com/foidkiller993/business_practices.git

## Реализация варианта
- **Часть А:** Уточнение завершения пула: shutdown -> awaitTermination(5 сек) -> shutdownNow при таймауте/прерывании
- **Часть Б:** `int addForcedShutdownCount(BatchResult r)`

## Сборка и запуск (JDK 21 / 25)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr13.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr13.SelfCheck --interactive
```
