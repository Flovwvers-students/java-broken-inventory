# Отчёт по практике «Сломанный инвентарь» (Java)

**Студент:** Макаров Артем  
**Группа:** 32/2 (М3-02030102-1о2)  
**GitHub:** @gmdlenthire  

---

## 1. Исходные расхождения с условием и их причины

При первичном запуске стартового кода до внесения правок:

- `InventoryDemo` выводил `[Attack: Sword, Drink: Potion]` два раза подряд вместо ожидаемого `[Attack: Sword, Empty: Potion]` при втором вызове.
- `InventoryTests` падал на 4 из 5 тестов:
  1. `duplicate code` (`expected false, got true`) - метод `Inventory.add(item)` не проверял наличие кода в коллекции и всегда добавлял объект в `ArrayList`.
  2. `search by text` (`expected Optional[...], got null`) - метод `Inventory.findByCode(code)` сравнивал строки через `==` (ссылочное равенство вместо `.equals()`) и возвращал `null` вместо `Optional.empty()`.
  3. `missing code` (`expected Optional.empty, got null`) - при отсутствии элемента `findByCode` возвращал `null` вместо `Optional.empty()`.
  4. `use order and potion quantity` (`expected [Attack: Sword, Empty: Potion], got [Attack: Sword, Drink: Potion]`) - метод `Potion.use()` не уменьшал количество зелья после применения.
- Дополнительно при аудите стартового кода были выявлены:
  - использование `List<Item>` вместо `Map<String, Item>` в `Inventory`;
  - возврат изменяемого `ArrayList` в `Inventory.listCodes()` вместо неизменяемого снимка;
  - нарушения кодстайла курса в `InventoryDemo` (неименованные строковые литералы в `main`) и `InventoryTests` (параметр `catch` назван `failure` вместо `exception`, неименованные литералы и списки в тестах).

---

## 2. Внесённые исправления

1. **[src/inventory/Potion.java](src/inventory/Potion.java):**
   - В `use()` при положительном количестве выполняется `setQuantity(getQuantity() - QUANTITY_STEP)`, после чего возвращается `"Drink: " + getName()`. При нулевом количестве возвращается `"Empty: " + getName()`.
2. **[src/inventory/Inventory.java](src/inventory/Inventory.java):**
   - Внутреннее хранилище заменено на `Map<String, Item> items = new LinkedHashMap<>()`.
   - `add(Item item)` возвращает `false` для `null` и для уже существующего в `items` ключа (`items.containsKey(item.getCode())`).
   - `findByCode(String code)` возвращает `Optional.empty()` для `null` и `Optional.ofNullable(items.get(code))` для остальных ключей.
   - `removeByCode(String code)` возвращает `false` для `null`, иначе `items.remove(code) != null`.
   - `listCodes()` возвращает неизменяемый снимок через `List.copyOf(items.keySet())`.
   - `useAll()` обходит `items.values()` в порядке добавления.
3. **[src/inventory/InventoryDemo.java](src/inventory/InventoryDemo.java) и [tests/inventory/InventoryTests.java](tests/inventory/InventoryTests.java):**
   - Код приведён к кодстайлу курса Java (`Java_Code_Style.txt`): строковые и числовые тестовые данные вынесены в именованные константы и переменные, параметр блока `catch` переименован в `exception`, сохранены публичные сигнатуры и все 5 исходных тестов.
   - Добавлены 5 новых тестов:
     - `testNullAddAndRemove` - `add(null)`, `removeByCode(null)`, удаление отсутствующего кода;
     - `testSameNameDifferentCodesAndCaseSensitivity` - разные коды с одинаковым именем и различие регистра кодов;
     - `testRemoveReaddAndClear` - сохранение порядка при удалении, помещение повторно добавленного кода в конец, повторный `clear()`;
     - `testNegativeQuantity` - обнуление отрицательного количества в конструкторе и `setQuantity` для `Potion` и `Weapon`;
     - `testListCodesSnapshot` - проверка `UnsupportedOperationException` при попытке изменить список и неизменности старого снимка после `add`, `removeByCode` и `clear`.

---

## 3. Теоретические обоснования

### Почему выбрана реализация `LinkedHashMap<String, Item>`
- Требования задания требуют хранения пар «код - предмет» в `Map<String, Item>` с **сохранением порядка добавления** для `listCodes()` и `useAll()`, сохранением порядка оставшихся элементов при удалении и добавлением заново вставленного кода в конец.
- `LinkedHashMap` обеспечивает поиск, вставку и удаление по строковому ключу (с учётом регистра через `String.equals()`/`hashCode()`) за $O(1)$ и при этом поддерживает двусвязный список записей в порядке вставки. В отличие от `HashMap` (порядок не гарантируется) и `TreeMap` (лексикографическая сортировка вместо порядка добавления), `LinkedHashMap` точно соответствует требованиям задачи.

### Чем пустой `Optional` отличается от `null`
- `Optional.empty()` - это валидный объект-контейнер, который явно отражает возможное отсутствие значения на уровне сигнатуры метода `Optional<Item> findByCode(String)`.
- С пустым `Optional` можно безопасно работать через `isPresent()`, `isEmpty()`, `orElse(...)`, не рискуя получить `NullPointerException`. Возврат `null` вместо `Optional` нарушает контракт метода и приводит к немедленному `NullPointerException` при вызове любых методов `Optional` у результата поиска.

### Как тест подтверждает, что `listCodes()` возвращает снимок
- В тесте `testListCodesSnapshot` после добавления первого предмета сохраняется ссылка `List<String> snapshot = inventory.listCodes()`.
- Затем проверяются оба свойства снимка:
  1. Попытка изменить список напрямую (`snapshot.add(...)`) гарантированно выбрасывает `UnsupportedOperationException` (неизменяемость).
  2. Последующие операции над инвентарём (`add`, `removeByCode`, `clear`) не изменяют ранее полученный `snapshot` - `expectEqual(expectedInitialSnapshot, snapshot, ...)` подтверждает независимость снимка от состояния `Inventory`.

---

## 4. Сборка и результаты проверки

* **Окружение:** OpenJDK 21 LTS (`21.0.11`, флаг `--release 17`, кодировка `UTF-8`).
* **Команды:**

```sh
javac --release 17 -encoding UTF-8 -Xlint:all -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

* **Вывод `InventoryDemo`:**

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

* **Вывод `InventoryTests` (10 из 10 пройдено):**

```text
PASS empty inventory
PASS duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS null add and remove
PASS same name different codes and case sensitivity
PASS remove readd and clear
PASS negative quantity
PASS list codes snapshot
```
