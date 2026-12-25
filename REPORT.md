# Отчёт по практике Java — сломанный инвентарь

- **ФИО:** Захарченко Александр
- **Группа:** 33/2

## Найденные ошибки и их причины

1. **Не уменьшалось количество зелий (`src/inventory/Potion.java`)**
   - **Причина:** метод `Potion.use()` проверял, равно ли количество нулю, и при положительном количестве возвращал `"Drink: " + getName()`, но не вызывал `setQuantity(getQuantity() - 1)`.
   - **Проявление:** в `InventoryDemo` и тесте `use order and potion quantity` повторное использование единственного зелья снова возвращало `Drink: Potion`, а количество оставалось равным `1` вместо `0`.

2. **Допускались дубликаты кодов (`src/inventory/Inventory.java`)**
   - **Причина:** предметы хранились в `ArrayList<Item>`, а метод `add(Item item)` добавлял любой не-`null` объект без проверки наличия кода.
   - **Проявление:** падал тест `duplicate code` — второй предмет с тем же текстовым кодом добавлялся в инвентарь и увеличивал его размер.

3. **Сравнение кодов по ссылке и возврат `null` вместо пустого `Optional` (`src/inventory/Inventory.java`)**
   - **Причина:** в `findByCode(String code)` коды сравнивались оператором `==`, а при отсутствии совпадения возвращался `null`.
   - **Проявление:** падал тест `search by text` при передаче `new String("healing")` (другой объект с тем же текстом) и тест `missing code`, ожидавший `Optional.empty()`.

4. **Изменяемый список кодов (`src/inventory/Inventory.java`)**
   - **Причина:** `listCodes()` возвращал обычный `ArrayList<String>`, который вызывающий код мог модифицировать (`add`, `remove`, `clear`).

5. **Нарушения кодстайла в стартовом коде (`InventoryDemo.java`, `InventoryTests.java`)**
   - **Причина:** в `main` и тестах передавались неименованные строковые литералы и неименованные `List.of(...)` напрямую в аргументы методов, встречались повторяющиеся строковые литералы и неименованные числа, а в `runTest` параметр блока `catch` назывался `failure` вместо `exception`.

## Внесённые исправления

- В `Potion.java` добавлена константа `CONSUMED_QUANTITY = 1`, и при положительном количестве `use()` уменьшает остаток на `1` перед возвратом `"Drink: " + getName()`.
- В `Inventory.java` список `List<Item>` заменён на `Map<String, Item> items = new LinkedHashMap<>()`:
  - `add(Item item)` возвращает `false`, если передан `null` или код уже содержится в `items`;
  - `findByCode(String code)` возвращает `Optional.empty()` для `null` и `Optional.ofNullable(items.get(code))` для остальных кодов;
  - `removeByCode(String code)` проверяет `null` и наличие ключа, удаляет запись и сохраняет порядок оставшихся элементов;
  - `listCodes()` возвращает `List.copyOf(items.keySet())`;
  - `useAll()` обходит `items.values()` в порядке добавления.
- В `InventoryDemo.java` и `InventoryTests.java` приведены в соответствие с кодстайлом курса именование данных, константы и `catch (... exception)`.
- В `InventoryTests.java` сохранены исходные 5 тестов и добавлены 7 новых проверок (работа с `null`, одинаковые имена у разных кодов, регистр кодов, удаление и повторное добавление, очистка и повторная очистка, отрицательное количество и валидация `Item`, свойства снимка `listCodes()`).

## Ответы на вопросы

### Почему выбрана реализация `LinkedHashMap`

`HashMap` не гарантирует порядок обхода ключей и значений, тогда как условие требует сохранять порядок добавления предметов в `listCodes()` и `useAll()`, сохранять порядок оставшихся элементов после `removeByCode()`, а повторно добавленный после удаления код помещать в конец. `LinkedHashMap` обеспечивает доступ по ключу за $O(1)$ в среднем и поддерживает двусвязный список записей именно в порядке вставки.

### Чем пустой `Optional` отличается от `null`

`null` — отсутствие ссылки на объект; попытка вызвать метод на `null` приводит к `NullPointerException`, и по сигнатуре метода не всегда очевидно, может ли результат отсутствовать. `Optional.empty()` — полноценный объект-контейнер, явно отражающий в возвращаемом типе `Optional<Item>`, что предмет может быть не найден, и позволяющий безопасно обработать отсутствие результата через `isPresent()`, `isEmpty()` или `orElse(...)` без риска `NullPointerException`.

### Как тест подтверждает, что `listCodes()` возвращает снимок

Тест `testListCodesSnapshot` проверяет оба свойства снимка отдельно:
1. **Неизменяемость:** попытки вызвать `snapshot.add(...)`, `snapshot.remove(0)` и `snapshot.clear()` перехватываются и обязаны выбросить `UnsupportedOperationException`.
2. **Независимость от исходной коллекции:** после получения `snapshot` в инвентарь добавляется новый предмет, затем удаляется существующий и выполняется `clear()`, и после каждого шага проверяется, что содержимое ранее полученного `snapshot` осталось прежним (`[sword, healing]`), тогда как повторный вызов `inventory.listCodes()` отражает актуальное состояние.

## Результаты сборки и тестов

Команды проверки (JDK 17+):

```sh
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

Вывод `InventoryDemo`:

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

Вывод `InventoryTests` (12 из 12 тестов пройдено):

```text
PASS empty inventory
PASS duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS null add and remove
PASS same name different codes
PASS case sensitive codes
PASS remove order and readd
PASS clear and repeated clear
PASS negative quantity and item validation
PASS list codes snapshot
```