# Отчёт по практике «Сломанный инвентарь»

- **Студент:** Маказан Иван Владимирович
- **Группа:** 33А

## Первые расхождения до исправлений

После форка и запуска исходного проекта командами из `README.md` были получены следующие результаты:

- `InventoryDemo` вывел `[Attack: Sword, Drink: Potion]` два раза подряд, хотя у зелья было количество `1` и второй вызов должен был вернуть `Empty: Potion`.
- Из 5 исходных тестов `InventoryTests` прошёл только `empty inventory`, а 4 упали:
  - `duplicate code`: `expected false, got true` — добавился дубликат по коду.
  - `search by text`: `expected Optional[...], got null` — предмет с равным по тексту кодом не найден, вернулся `null`.
  - `missing code`: `expected Optional.empty, got null` — вместо пустого `Optional` вернулся `null`.
  - `use order and potion quantity`: `expected [Attack: Sword, Empty: Potion], got [Attack: Sword, Drink: Potion]`.

## Найденные ошибки и их причины

1. **`Potion.use()`** — при положительном количестве метод возвращал `"Drink: " + getName()`, но не уменьшал `quantity` на 1, из-за чего зелье оставалось бесконечным.
2. **`Inventory` хранил предметы в `ArrayList<Item>`** — не обеспечивалась уникальность кодов. Метод `add(item)` добавлял любой не-`null` предмет, даже если код уже присутствовал в инвентаре.
3. **`Inventory.findByCode(code)`** — сравнивал строки оператором `==` (сравнение ссылок вместо содержимого) и возвращал `null` вместо `Optional.empty()`, если предмет не найден.
4. **`Inventory.removeByCode(code)`** — при хранении в `List` удалял элементы через `removeIf`, не защищая явно случай `code == null` и не опираясь на ключ в `Map`.
5. **`Inventory.listCodes()`** — возвращал обычный изменяемый `ArrayList<String>`, который вызывающий код мог свободно модифицировать.
6. **Нарушения кодстайла в стартовом коде** — в `InventoryDemo.java` строковые тестовые данные передавались в конструкторы напрямую литералами, а в `InventoryTests.java` ожидаемые списки и повторяющиеся тестовые строки не были вынесены в именованные переменные и константы.

## Выполненные исправления

- В `src/inventory/Potion.java` добавлено уменьшение количества на `1` через `setQuantity(getQuantity() - QUANTITY_STEP)` перед возвратом `"Drink: " + getName()`.
- В `src/inventory/Inventory.java` внутреннее хранилище переведено на `Map<String, Item> items = new LinkedHashMap<>()`.
  - `add(item)` проверяет `item == null` и `items.containsKey(code)`; дубликаты отклоняются с возвратом `false` без перезаписи существующей записи.
  - `findByCode(code)` возвращает `Optional.empty()` при `code == null` и `Optional.ofNullable(items.get(code))` в остальных случаях.
  - `removeByCode(code)` возвращает `false` для `null` и отсутствующего кода, иначе удаляет запись из карты и возвращает `true`.
  - `listCodes()` возвращает неизменяемый снимок `List.copyOf(items.keySet())`.
  - `useAll()` обходит `items.values()` в порядке добавления и собирает результаты `item.use()`.
- `src/inventory/InventoryDemo.java` и `tests/inventory/InventoryTests.java` приведены к кодстайлу курса.
- В `tests/inventory/InventoryTests.java` сохранены все 5 исходных тестов и добавлены 7 новых: `null` при добавлении и удалении, одинаковые имена у разных кодов, чувствительность к регистру, порядок при удалении и повторном добавлении в конец, очистка и повторная очистка, отрицательное количество и правила конструктора `Item`, неизменяемость и изоляция снимка кодов.

## Ответы на контрольные вопросы

### Почему выбрана реализация `LinkedHashMap`

`Map<String, Item>` гарантирует уникальность кодов и быстрый поиск/удаление по ключу с сравнением через `equals()` (с учётом регистра). Обычный `HashMap` не сохраняет порядок добавления, а `TreeMap` сортирует ключи по алфавиту. `LinkedHashMap` поддерживает порядок вставки: при обходе `keySet()` и `values()` предметы идут строго в том порядке, в котором были добавлены; удаление не нарушает порядок оставшихся, а повторно добавленный после удаления код попадает в конец.

### Чем пустой `Optional` отличается от `null`

`Optional.empty()` — это полноценный объект-обёртка, а не пустая ссылка. Сигнатура `Optional<Item>` явно показывает вызывающему коду, что предмет может отсутствовать, и позволяет безопасно вызывать `isEmpty()`, `isPresent()`, `orElse(...)` без риска `NullPointerException`. Возврат `null` из метода, который объявлен как возвращающий `Optional`, ломает контракт и приводит к `NullPointerException` при первой же попытке проверить результат.

### Как тест подтверждает, что `listCodes()` возвращает снимок

В методе `testCodeSnapshotImmutability` проверяются оба свойства снимка:
1. Неизменяемость — попытки вызвать `snapshot.add(...)`, `snapshot.remove(0)` и `snapshot.clear()` должны выбрасывать `UnsupportedOperationException`.
2. Изоляция от дальнейших изменений инвентаря — после получения снимка в инвентарь добавляется новый предмет (`shield`), удаляется существующий (`sword`) и вызывается `clear()`, после каждого шага проверяется, что ранее полученный `snapshot` по-прежнему равен `[sword, healing]`.

## Сборка и результаты проверки

Команды проверки:

```sh
javac --release 21 -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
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

Вывод `InventoryTests`:

```text
PASS empty inventory
PASS duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS null add and remove
PASS same name with different codes
PASS case sensitive codes
PASS remove order and reinsert
PASS clear and repeat clear
PASS negative quantity and item rules
PASS code snapshot immutability
```
