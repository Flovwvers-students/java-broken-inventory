# Отчёт по практике Java — «Сломанный инвентарь»

* **Студент:** Горшенина Дарья
* **Группа:** м3-02.03.0103-1о/1
* **Ветка форка:** `gorshenina-darya`

## 1. Обнаруженные ошибки в стартовом коде, их причины и исправления

| Файл и метод | Симптом (ошибка при запуске) | Причина в стартовом коде | Внесённое исправление |
|---|---|---|---|
| `src/inventory/Potion.java` (`use()`) | При повторном вызове `useAll()` или `use()` зелье с начальным количеством `1` снова возвращало `Drink: Potion` вместо `Empty: Potion` (`Failed test: use order and potion quantity`) | Метод проверял `getQuantity() == 0`, но при положительном количестве не уменьшал остаток зелья на `1` | Добавлено уменьшение количества на `1` через `setQuantity(currentQuantity - 1)` перед возвратом `"Drink: " + getName()` |
| `src/inventory/Inventory.java` (хранилище и `add(Item)`) | При добавлении предмета с уже существующим кодом возвращалось `true` и в инвентарь попадал дубликат (`Failed test: duplicate code`) | Вместо `Map<String, Item>` использовался `List<Item>`, а метод `add` не проверял наличие кода в коллекции | Внутреннее хранилище заменено на `Map<String, Item>` (`new LinkedHashMap<>()`); в `add` добавлена проверка `items.containsKey(code)` с возвратом `false` |
| `src/inventory/Inventory.java` (`findByCode(String)`) | Поиск по новой строке с тем же текстом (`new String("healing")`) возвращал `null`, а поиск отсутствующего кода возвращал `null` вместо `Optional.empty()` (`Failed tests: search by text, missing code`) | Коды сравнивались по ссылке оператором `==` вместо `equals`, а при отсутствии элемента возвращался `null` вместо пустого `Optional` | При `code == null` возвращается `Optional.empty()`, иначе `Optional.ofNullable(items.get(code))` (поиск по ключу сравнивает строки через `equals` с учётом регистра) |
| `src/inventory/Inventory.java` (`removeByCode(String)`) | При передаче `null` или работе со списком логика опиралась на перебор списка `removeIf` | Не было явной проверки `code == null` и удаления по ключу из `Map` | При `code == null` возвращается `false`, иначе выполняется `items.remove(code) != null` |
| `src/inventory/Inventory.java` (`listCodes()`) | Возвращался обычный изменяемый `ArrayList`, который можно модифицировать извне | Метод вручную копировал ключи в `new ArrayList<>()` | Возвращается неизменяемый снимок `List.copyOf(items.keySet())` |
| `tests/inventory/InventoryTests.java` | Отсутствовали проверки граничных случаев и нарушалось именование переменной исключения в `runTest` (§8) | Стартовый набор содержал только 5 базовых проверок | Переменная исключения переименована в `exception`, добавлены 6 новых тестов (`null`, одинаковые имена у разных кодов, регистр, удаление и повторное добавление, очистка, отрицательное количество и неизменяемость снимка кодов) |

## 2. Ответы на теоретические вопросы

1. **Почему выбрана коллекция `LinkedHashMap`:**
   Она связывает строковый ключ с объектом за константное время и при этом сохраняет порядок добавления записей. При удалении одного элемента остальные остаются на своих местах, а повторно добавленный ключ попадает в конец списка.
2. **Чем пустой `Optional` отличается от `null`:**
   Возврат `null` не виден в сигнатуре метода и при обращении без проверки вызывает `NullPointerException`. Пустой `Optional` явно сообщает об отсутствии объекта и позволяет безопасно проверить результат через `isEmpty()` или задать запасное значение через `orElse(...)`.
3. **Как тест проверяет неизменяемость снимка кодов:**
   В тесте `testCodesSnapshotImmutability` проверяются два свойства: попытка вызвать `snapshot.add(...)` приводит к `UnsupportedOperationException`, а последующее добавление новых предметов и очистка коллекции не меняют содержимое ранее сохранённого списка.

## 3. Сборка и проверка

Сборка и запуск выполнены на OpenJDK 21 с целевой версией `--release 17`:

    javac --release 17 -encoding UTF-8 -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
    java -cp out inventory.InventoryDemo
    java -cp out inventory.InventoryTests

### Вывод демонстрации (`InventoryDemo`)

* **До исправлений:** `[sword, healing]` -> `[Attack: Sword, Drink: Potion]` -> `[Attack: Sword, Drink: Potion]`
* **После исправлений:** `[sword, healing]` -> `[Attack: Sword, Drink: Potion]` -> `[Attack: Sword, Empty: Potion]`


### Результаты тестов (`InventoryTests`)

До исправлений падали 4 теста (`Failed tests: 4`). После исправлений все 11 тестов завершаются со статусом `PASS`:

| Тест | Ожидаемый результат | Фактический результат | Статус |
|---|---|---|---|
| `empty inventory` | `size = 0`, `listCodes = []`, `useAll = []` | `size = 0`, `listCodes = []`, `useAll = []` | `PASS` |
| `duplicate code` | Повторное добавление возвращает `false`, `size = 1`, сохраняется исходный предмет | Возвращено `false`, `size = 1`, сохраняется исходный предмет | `PASS` |
| `search by text` | `findByCode(new String("healing"))` возвращает `Optional` с исходным объектом | Возвращён `Optional` с исходным объектом | `PASS` |
| `missing code` | `findByCode("missing")` и `findByCode(null)` возвращают `Optional.empty()` | Возвращён `Optional.empty()` | `PASS` |
| `use order and potion quantity` | 1-й: `[Attack: Sword, Drink: Potion]`; 2-й: `[Attack: Sword, Empty: Potion]`, остаток `0` | 1-й: `[Attack: Sword, Drink: Potion]`; 2-й: `[Attack: Sword, Empty: Potion]`, остаток `0` | `PASS` |
| `null add and remove` | `add(null)`, `removeByCode(null)` и `removeByCode("missing")` возвращают `false` | Возвращено `false`, размер не изменился | `PASS` |
| `same names and case sensitivity` | Коды `"healing"` и `"HEALING"` с одинаковым именем добавляются оба (`size = 2`) | Оба предмета добавлены (`size = 2`) и найдены по своим кодам | `PASS` |
| `remove and readd order` | После удаления `"sword"` остаётся `["healing"]`; после повторного добавления — `["healing", "sword"]` | Порядок `["healing"]`, затем `["healing", "sword"]` | `PASS` |
| `clear inventory` | После `clear()` и повторного `clear()` размер `0`, список кодов `[]` | `size = 0`, `listCodes = []` | `PASS` |
| `negative quantity and validation` | Отрицательное количество становится `0`; пробельный код даёт `IllegalArgumentException`, имя `null` — `NullPointerException` | Количество равно `0`; выброшены ожидаемые исключения | `PASS` |
| `codes snapshot immutability` | `snapshot.add(...)` даёт `UnsupportedOperationException`; изменение и очистка инвентаря не меняют `snapshot` | Выброшено `UnsupportedOperationException`, старый снимок остался `["sword"]` | `PASS` |
