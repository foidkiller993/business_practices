# Практическая работа №15 — Проектирование расширяемого модуля уведомлений (Strategy, Factory, DI, OCP)

- **Студент:** Суслов Михаил Дмитриевич (ЭФБО-12-25, зачётная книжка 25T1010)
- **Вариант:** 10
- **Дата:** 10.12.2026
- **Репозиторий:** https://github.com/foidkiller993/business_practices.git

## Реализация варианта
- **Часть А:** Правило валидации INTERNAL: начинается с буквы и содержит только буквы и цифры
- **Часть Б:** `boolean addInternalFormatTest(String id)`

## Сборка и запуск (JDK 21 / 25)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr12.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr12.SelfCheck --interactive
```
