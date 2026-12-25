# Отчёт по практике Java: исправление инвентаря

- **Студент:** Тарасевич Олеся
- **Группа:** 32/2

## Анализ исходных дефектов

При разборе стартового проекта и запуске проверок были выявлены следующие проблемы:

1. **Неизменный остаток зелья (`src/inventory/Potion.java`)**
   В методе `use()` проверялось, не равно ли количество нулю, но при успешном применении остаток не уменьшался. Из-за этого зелье с количеством `1` можно было использовать бесконечно, и каждый вызов возвращал `Drink: Potion`.

2. **Отсутствие контроля уникальности кодов (`src/inventory/Inventory.java`)**
   Хранение предметов в `ArrayList` позволяло без ограничений добавлять несколько предметов с одинаковым кодом, что нарушало требование уникальности.

3. **Некорректный поиск по коду (`src/inventory/Inventory.java`)**
   В `findByCode()` строки сравнивались через `==` (по ссылке, а не по содержимому), а при отсутствии предмета возвращался `null` вместо `Optional.empty()`. В результате поиск по новой строке с тем же текстом не находил предмет, а отсутствие кода приводило к нарушению контракта `Optional`.

4. **Утечка изменяемого списка из `listCodes()` (`src/inventory/Inventory.java`)**
   Метод отдавал обычный `ArrayList`, который внешний код мог свободно изменять (`add`, `remove`, `clear`).

5. **Несоответствие требованиям кодстайла**
   В демонстрационном классе и тестах встречались неименованные литералы, сокращения и неподходящие имена переменных в блоках `catch`.

## Что исправлено в текущем решении

- **`src/inventory/Potion.java`:** добавлены константы `EMPTY_STOCK = 0` и `DOSE_AMOUNT = 1`. В `use()` текущее количество сохраняется в локальную переменную `currentQuantity`; если оно не превышает `EMPTY_STOCK`, возвращается `String.format("Empty: %s", getName())`. Иначе остаток уменьшается через `setQuantity(currentQuantity - DOSE_AMOUNT)`, и возвращается `String.format("Drink: %s", getName())`.
- **`src/inventory/Inventory.java`:** коллекция заменена на `Map<String, Item> storage`, инициализируемую в конструкторе `Inventory()` как `new LinkedHashMap<>()`:
  - `add(Item item)` отсекает `null` и добавляет предмет через `storage.putIfAbsent(item.getCode(), item) == null`, гарантируя уникальность кода;
  - `findByCode(String code)` возвращает `Optional.empty()` для `null`, а в остальных случаях — `Optional.ofNullable(foundItem)`, где `foundItem = storage.get(code)`;
  - `removeByCode(String code)` проверяет `code == null` и возвращает `storage.remove(code) != null`;
  - `listCodes()` копирует ключи в отдельный список `List<String> codes = new ArrayList<>(storage.keySet())` и возвращает `Collections.unmodifiableList(codes)`;
  - `useAll()` создаёт список `results` с начальной ёмкостью `storage.size()` и последовательно собирает результаты `currentItem.use()` по `storage.values()`.
- **`src/inventory/Item.java` и `src/inventory/Weapon.java`:** в `Item` введена константа `MINIMUM_ALLOWED_QUANTITY = 0`, ограничение количества вынесено в приватный метод `clampQuantity(int value)`, а форматирование строк в `use()` обоих классов выполняется через `String.format(...)`.
- **`src/inventory/InventoryDemo.java`:** входные значения вынесены в `private static final` константы (`WEAPON_CODE`, `WEAPON_TITLE`, `POTION_CODE`, `POTION_TITLE`, `STARTING_QUANTITY`), локальные переменные переименованы в `backpack`, `sword`, `healingPotion`.

## Ответы на контрольные вопросы

### Зачем используется `LinkedHashMap`

Обычная `HashMap` не гарантирует порядок перебора элементов. По условию `listCodes()` и `useAll()` должны сохранять порядок добавления предметов, удаление элемента не должно нарушать порядок оставшихся, а повторно добавленный после удаления код должен оказываться в конце. `LinkedHashMap` совмещает быстрый поиск по ключу (в среднем $O(1)$) с поддержанием порядка вставки элементов.

### Разница между `Optional.empty()` и `null`

Возврат `null` скрыт от компилятора и легко приводит к `NullPointerException`, если вызывающий код забудет выполнить проверку. Возвращаемый тип `Optional<Item>` явно предупреждает в сигнатуре метода, что предмет может отсутствовать, а `Optional.empty()` является корректным объектом, с которым безопасно работать через `isEmpty()`, `isPresent()` или `orElse(...)`.

### Отличие снимка (snapshot) от представления коллекции (view) и проверка в тестах

- **Представление (view)** — например, `storage.keySet()` или `Collections.unmodifiableList(исходныйСписок)` — не копирует данные, а ссылается на исходную коллекцию. Если после получения представления изменить `storage` (добавить, удалить элемент или очистить инвентарь), эти изменения сразу отразятся в представлении.
- **Снимок (snapshot)** — это независимая копия состояния на момент вызова. В `listCodes()` сначала создаётся новый `ArrayList<>(storage.keySet())`, который отвязан от `storage`, а затем он оборачивается в `Collections.unmodifiableList(codes)`, чтобы запретить модификацию снаружи.

В `InventoryTests` (`testListCodesSnapshot`) проверяются оба требования:
1. Попытки изменить полученный список (`add`, `remove`, `clear`) завершаются `UnsupportedOperationException`.
2. Последующие операции над `Inventory` (`add`, `removeByCode`, `clear`) меняют результат новых вызовов `inventory.listCodes()`, но не затрагивают ранее сохранённый снимок.

## Сборка и результаты проверки

Проверка выполнена на **JDK 21** со строгими флагами компиляции:

```sh
javac --release 21 -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

Вывод `InventoryDemo`:

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

Вывод `InventoryTests` (пройдены все 12 проверок):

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