# Практическая работа №14 — Модульное тестирование JUnit 5, граничные проверки и устранение дефектов

- **Студент:** Суслов Михаил Дмитриевич (ЭФБО-12-25, зачётная книжка 25T1010)
- **Вариант:** 10
- **Дата:** 10.12.2026
- **Репозиторий:** https://github.com/foidkiller993/business_practices.git

## Реализация варианта
- **Часть А:** Граница повышенного коэффициента KPI изменена с 80 на 100
- **Часть Б:** `void addIndependenceTest()`

## Сборка и запуск (JDK 21 / 25)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src\main\java).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr11.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr11.SelfCheck --interactive
```
