# Практическая работа №3-4 — Типы данных, арифметика и корректный расчёт показателей заказа

- **Студент:** Суслов Михаил Дмитриевич (ЭФБО-12-25, зачётная книжка 25T1010)
- **Вариант:** 10 (таблица 1–8 по зачётной книжке 25T1010: 10 mod 8 + 1 = 3)
- **Дата:** 10.12.2026
- **Репозиторий:** https://github.com/foidkiller993/business_practices.git

## Реализация варианта
- **Часть А:** Порог бесплатной обработки заказа = 20 000.00 руб.
- **Часть Б:** `double computeProcessingFee(double discountedAmount)`

## Сборка и запуск (JDK 21 / 25)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr01.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr01.SelfCheck --interactive
```
