# Практическая работа №12 — Stream API, Comparator, Optional и агрегирование данных о продажах

- **Студент:** Суслов Михаил Дмитриевич (ЭФБО-12-25, зачётная книжка 25T1010)
- **Вариант:** 10
- **Дата:** 10.12.2026
- **Репозиторий:** https://github.com/foidkiller993/business_practices.git

## Реализация варианта
- **Часть А:** В topSales порог «только очень крупных» сделок установлен 300 000.0
- **Часть Б:** `List<Sale> topSalesByManager(List<Sale> sales, String manager, int limit)`

## Сборка и запуск (JDK 21 / 25)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr09.SelfCheck
```

Интерактивный режим:
```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp out ru.edu.pr09.SelfCheck --interactive
```
