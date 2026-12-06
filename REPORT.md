# Отчёт по практике Java — сломанный инвентарь

- **ФИО:** Фамилия Имя Отчество
- **Группа:** НАЗВАНИЕ

## 1. Первые расхождения на исходном коде

При запуске стартовой версии проекта были зафиксированы следующие расхождения с условием:

- `InventoryDemo` дважды выводил `[Attack: Sword, Drink: Potion]`, хотя зелье было одно и на втором вызове должно было вернуться `Empty: Potion`.
- В `InventoryTests` прошёл только 1 из 5 тестов (`empty inventory`), а 4 теста упали (`duplicate code`, `search by text`, `missing code`, `use order and potion quantity`).

## 2. Обнаруженные ошибки и их причины

1. **Добавление дубликатов кодов (`Inventory.add`)**  
   Внутри `Inventory` предметы хранились в `ArrayList<Item>`, а метод `add` вызывал `items.add(item)` без проверки, существует ли уже такой код. В результате дубликат добавлялся в список, и метод возвращал `true` вместо `false`.
2. **Сравнение строк по ссылке вместо содержимого (`Inventory.findByCode`)**  
   Поиск проверял условие `item.getCode() == code`. Оператор `==` сравнивает ссылки в памяти, поэтому новый объект `String` с тем же текстом не находился.
3. **Возврат `null` вместо пустого `Optional` (`Inventory.findByCode`)**  
   Если предмет не был найден или в метод передавали `null`, возвращался `null` вместо `Optional.empty()`.
4. **Возврат изменяемого списка (`Inventory.listCodes`)**  
   Метод возвращал обычный `ArrayList`, который вызывающий код мог свободно изменять (`add`, `clear` и т.д.), вместо неизменяемого снимка.
5. **Зелье не расходовалось при использовании (`Potion.use`)**  
   При положительном количестве метод возвращал `"Drink: " + getName()`, но не уменьшал `quantity` на 1, из-за чего зелье никогда не становилось пустым.
6. **Нарушения кодстайла курса (`InventoryDemo.java`, `InventoryTests.java`)**  
   В стартовом коде тестовые строки и непустые списки `List.of(...)` передавались напрямую литералами без именованных переменных/констант, а параметр блока `catch` назывался `failure` вместо `exception`.

## 3. Внесённые исправления

- **`src/inventory/Inventory.java`:**
  - Хранилище переведено с `List<Item>` на `Map<String, Item>` на базе `LinkedHashMap`.
  - В `add(Item)` добавлена вставка через `items.putIfAbsent(item.getCode(), item) == null` (после проверки `item == null`).
  - В `findByCode(String)` для `null` возвращается `Optional.empty()`, а для остальных кодов — `Optional.ofNullable(items.get(code))`.
  - В `removeByCode(String)` добавлена проверка `code == null` и удаление через `items.remove(code) != null`.
  - В `listCodes()` возвращается неизменяемый снимок через `List.copyOf(items.keySet())`.
  - В `useAll()` выполняется обход `items.values()` в порядке добавления.
- **`src/inventory/Potion.java`:**
  - В `use()` добавлена константа `CONSUMED_QUANTITY = 1` и уменьшение количества через `setQuantity(getQuantity() - CONSUMED_QUANTITY)` перед возвратом `"Drink: " + getName()`.
- **`src/inventory/InventoryDemo.java`:**
  - Тестовые данные в `main` вынесены в именованные локальные переменные по требованиям кодстайла.
- **`tests/inventory/InventoryTests.java`:**
  - Сохранены все 5 исходных проверок и добавлены 7 новых тестов: `null` при добавлении и удалении, одинаковые имена у разных кодов, регистрозависимость кодов, очистка `clear()`, удаление с повторным добавлением, отрицательное количество и проверка снимка `listCodes()`.
  - Код тестов приведён в соответствие с кодстайлом курса (вынесены константы и переменные-«коробки», параметр `catch` переименован в `exception`).

## 4. Ответы на теоретические вопросы

### Почему выбрана реализация `LinkedHashMap`
`LinkedHashMap` сочетает хэш-таблицу и двусвязный список: поиск, вставка и удаление по ключу выполняются в среднем за `O(1)`, ключи `String` сравниваются по содержимому с учётом регистра (через `equals`/`hashCode`), а порядок добавления элементов строго сохраняется. При удалении порядок оставшихся записей не нарушается, а повторно добавленный после удаления код попадает в конец. `HashMap` не подходит, так как не гарантирует порядок, а `TreeMap` сортирует ключи по алфавиту вместо порядка добавления.

### Чем пустой `Optional` отличается от `null`
`Optional.empty()` — это существующий объект-контейнер, который явно обозначает отсутствие результата на уровне типа возвращаемого значения. С ним можно безопасно работать через методы `isPresent()`, `isEmpty()`, `orElse(...)` и `ifPresent(...)` без риска получить `NullPointerException`. Возврат `null` из метода, возвращающего `Optional<Item>`, нарушает его контракт и приводит к `NullPointerException` при попытке вызвать любой метод на результате.

### Как тест подтверждает, что `listCodes()` возвращает снимок
Тест `testListCodesSnapshot` сохраняет результат `inventory.listCodes()` в переменную `snapshot` и проверяет два свойства:
1. **Неизменяемость:** попытки вызвать `snapshot.add(...)` и `snapshot.clear()` перехватываются вспомогательным методом `expectThrows`, который подтверждает выброс `UnsupportedOperationException`.
2. **Независимость от дальнейших изменений инвентаря:** после вызова `inventory.add(...)`, `inventory.removeByCode(...)` и `inventory.clear()` содержимое ранее полученного `snapshot` каждый раз сравнивается с исходным списком `expectedSnapshot` и остаётся прежним.

## 5. Результаты сборки и тестирования

Команды сборки и запуска:

```bash
javac --release 17 -encoding UTF-8 -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```
### Вывод InventoryDemo:
```bash
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```
### Вывод InventoryTests:
```bash
PASS empty inventory
PASS duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS null add and remove
PASS same name different codes
PASS case sensitive codes
PASS clear inventory
PASS remove and add again
PASS negative quantity
PASS list codes snapshot
```