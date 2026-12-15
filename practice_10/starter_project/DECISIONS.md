# Проектные решения — Практическая работа №10

- **Студент:** Суслов Михаил Дмитриевич
- **Группа:** ЭФБО-12-25
- **Зачётная книжка:** 25T1010
- **Вариант:** 10
- **Тема:** Интерфейсы, полиморфизм и замена условной логики (Strategy, Factory)
- **Пакет:** `ru.edu.pr07`
- **Дата сдачи:** 10.12.2026
- **Репозиторий:** https://github.com/foidkiller993/business_practices.git

---

## 1. Индивидуальный вариант

**Часть А (изменённое правило):** R6: StandardCourierPolicy.supports также проверяет distanceKm <= 100
В классе StandardCourierPolicy (константа MAX_DISTANCE_KM = 100.0) добавлена проверка
distanceKm <= 100.0 в дополнение к weightKg <= 20.0. Значение 100.0 включается (5000.0
руб.), а 100.1 отклоняется исключением IllegalArgumentException.

**Часть Б (новый метод анализа/проверки):** `List<String> addUnsupportedReasons(DeliveryRequest r)`
Метод в DeliveryService проверяет ограничения каждого типа доставки (STANDARD, EXPRESS,
общие отрицательные поля) и возвращает список строковых причин несовместимости, например
«STANDARD: расстояние > 100».

```java
DeliveryPolicy standard = factory.get(DeliveryType.STANDARD);
if (!standard.supports(new DeliveryRequest(DeliveryType.STANDARD, r.distanceKm(), r.weightKg(), r.orderAmount()))) {
    if (r.weightKg() > StandardCourierPolicy.MAX_WEIGHT_KG) reasons.add("STANDARD: вес > 20");
    if (r.distanceKm() > StandardCourierPolicy.MAX_DISTANCE_KM) reasons.add("STANDARD: расстояние > 100");
}
```

---

## 2. Ключевые архитектурные решения

### Решение 1. Паттерн Strategy и фабрика DeliveryPolicyFactory без формул расчёта
- **Формулировка:** DeliveryService не содержит условного ветвления по DeliveryType, а получает стратегию
через DeliveryPolicyFactory.get(type) и полиморфно вызывает supports/calculateCost
(R2, R4, R8).
- **Альтернатива:** Оставить switch/if-else цепочку по типу доставки внутри DeliveryService.calculate.
- **Обоснование:** Разделение ответственности позволяет добавлять или менять правила одной политики (как
distanceKm <= 100 в StandardCourierPolicy), не затрагивая сервис и соседние политики.

### Решение 2. Базовая стоимость ExpressPolicy (1000.0) и диагностика ограничений
- **Формулировка:** ExpressPolicy рассчитывает стоимость по базовой формуле max(1000, distanceKm * 100) +
1% суммы заказа (R7), а диагностический метод addUnsupportedReasons использует
политики из фабрики.
- **Альтернатива:** Дублировать формулы проверки в клиентском интерфейсе до вызова сервиса.
- **Обоснование:** Концентрирует все лимиты (MAX_WEIGHT_KG, MAX_DISTANCE_KM) в самих стратегиях и
обеспечивает информативную диагностику отказов.

---

## 3. Анализ антипаттерна

```java
if (type == EXPRESS) { ... }
else if (type == STANDARD) { ... }
else if (type == PICKUP) { ... }
```

Монолитная цепочка if-else по типу доставки нарушает правила R2, R8 и принцип
открытости/закрытости (OCP, R9). При изменении лимита расстояния для STANDARD или добавлении
нового способа доставки приходится редактировать центральный метод сервиса, повышая риск
регрессии. Исправление: инкапсулировать каждый тариф в отдельной реализации DeliveryPolicy и
выбирать её через DeliveryPolicyFactory.

---

## 4. Ответы на контрольные вопросы

**Вопрос 1.** Какой принцип ООП или паттерн в этой работе обеспечивает наибольшую гибкость при добавлении нового типа доставки и где он реализован?
Наибольшую гибкость обеспечивает паттерн Strategy в связке с полиморфизмом и принципом OCP
(правила R1, R2, R9). Контракт задан в интерфейсе DeliveryPolicy (методы supports и
calculateCost), а каждая стратегия (StandardCourierPolicy, ExpressPolicy, PickupPolicy)
реализует его независимо, благодаря чему DeliveryService не знает о конкретных классах.

**Вопрос 2.** Какой класс содержит ключевую логику выбора стратегии и почему вы разместили её именно там?
Логика выбора реализации по DeliveryType сосредоточена в классе DeliveryPolicyFactory (метод
get). Размещение выбора в отдельной фабрике соблюдает правило R4 (SRP): фабрика только
создаёт нужный объект политики, не зная о тарифах и не выполняя расчёты, а DeliveryService
получает готовую стратегию.

**Вопрос 3.** Как Activity-диаграмма отражает один конкретный участок вашего кода?
На Activity-диаграмме показан линейный полиморфный поток метода DeliveryService.calculate:
получение политики через DeliveryPolicyFactory.get(r.type()), ромб проверки
policy.supports(r) (включая distanceKm <= 100 и weightKg <= 20 для STANDARD), переход на
выброс IllegalArgumentException при false или на policy.calculateCost(r) при true.

**Вопрос 4.** Какое изменение требования в этой работе должно затронуть минимальное количество классов и почему?
Изменение конкретного тарифа или лимита (например, ограничение distanceKm <= 100 в варианте
10) затрагивает только один класс политики StandardCourierPolicy. Фабрика
DeliveryPolicyFactory, интерфейс DeliveryPolicy, ExpressPolicy и PickupPolicy не изменяются.

---

## 5. Итоги проверки (SelfCheck)

- Все модульные тесты и граничные пары варианта выполнены успешно: **22 / 22 PASS**.
- Data-driven проверка по `data/sample.csv` пройдена без расхождений.
