# Отчёт: сломанный инвентарь (Java)

**Студент:** Селезнев Роман
**Группа:** 33/2 (М3-02030103-1о2)
**GitHub:** @KnowoledgeDev
**JDK:** OpenJDK 17+ (`javac --release 17`)

## Найденные ошибки и их причины

| № | Место | Симптом | Причина |
|---|---|---|---|
| 1 | `Inventory.add` | повторный код добавлялся вторым предметом | список `List<Item>` не проверял уникальность кода |
| 2 | `Inventory.findByCode` | поиск по равной, но другой строке не находил предмет | сравнение ссылок `item.getCode() == code` вместо `equals` |
| 3 | `Inventory.findByCode` | для отсутствующего кода возвращался `null` | отсутствовал `Optional.empty()`, вызывающий код получал `NullPointerException` |
| 4 | `Inventory.removeByCode` | удаление по `null` и отсутствующему коду вело себя непредсказуемо | не было проверки `null`, `removeIf` смешивал поиск и удаление |
| 5 | `Inventory.listCodes` | ранее полученный список менялся вместе с инвентарём | возвращался новый изменяемый `ArrayList`, но требование — неизменяемый снимок |
| 6 | `Potion.use` | одно зелье можно было выпить дважды: `Drink`, затем снова `Drink` | количество не уменьшалось |

## Что исправлено

1. `Inventory` хранит предметы в `Map<String, Item>` — выбран `LinkedHashMap`: доступ по коду за O(1), порядок добавления сохраняется, повторное добавление после удаления ставит код в конец.
2. `add` возвращает `false` для `null` и для уже существующего кода, не меняя инвентарь.
3. `findByCode` использует `Optional.ofNullable` и `Optional.empty()`, сравнение кодов выполняется через `equals` (через ключ `Map`).
4. `removeByCode` проверяет `null` и возвращает `false`, если кода нет; порядок остальных предметов сохраняется.
5. `listCodes` возвращает `List.copyOf(...)` — неизменяемый снимок текущего порядка.
6. `useAll` вызывает `use()` ровно один раз для каждого предмета в порядке добавления.
7. `Potion.use` уменьшает количество на 1 и возвращает `Drink: <имя>`; при нуле возвращает `Empty: <имя>` и оставляет 0.
8. Отрицательное количество в конструкторе и `setQuantity` превращается в 0 (было реализовано, проверено тестом).

## Почему выбран `LinkedHashMap`

`HashMap` не гарантирует порядок обхода, а задание требует порядок добавления в `listCodes` и `useAll`. `LinkedHashMap` совмещает хеш-поиск по коду с двусвязным списком порядка вставки. `TreeMap` дал бы сортировку по коду, а не порядок добавления.

## Пустой `Optional` и `null`

`Optional<Item>` в типе возвращаемого значения явно сообщает вызывающему коду, что предмет может отсутствовать. Компилятор заставляет обработать оба случая (`isPresent`, `orElse`, `ifPresent`), а `null` можно случайно разыменовать. Внутри `Optional.empty()` — это значение, а не отсутствие объекта, поэтому `findByCode` никогда не возвращает `null`.

## Как тест подтверждает снимок кодов

Тест `testCodesSnapshot`:

1. получает `List<String> snapshot = inventory.listCodes()`;
2. добавляет, удаляет и очищает предметы;
3. после каждого изменения проверяет, что `snapshot` по-прежнему равен `[first, second]`;
4. пытается выполнить `snapshot.add("fourth")` и ожидает `UnsupportedOperationException`.

Если бы `listCodes` возвращал представление внутренней коллекции или изменяемый список, первая же проверка после добавления упала бы.

## Сборка, запуск и результаты

```sh
javac --release 17 -encoding UTF-8 -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

Демонстрация:

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

Тесты:

```text
PASS empty inventory
PASS null and duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS same name for different codes
PASS case sensitive codes
PASS remove and order
PASS clear
PASS codes snapshot
PASS negative quantity
All inventory tests passed
```

## Использование ИИ

ИИ использовался: **Да**.

- Задача: исправление инвентаря и дополнение тестов.
- Запрос: найти причины ошибок в стартовом коде и предложить исправления по условию.
- Что предложил ИИ: заменить `List` на `LinkedHashMap`, использовать `Optional.ofNullable`/`Optional.empty()`, `List.copyOf`, `equals`, уменьшать количество в `Potion.use`.
- Что проверено самостоятельно: все пункты условия сопоставлены с кодом, проект собран `javac --release 17 -Xlint:all -Werror`, демонстрация и 11 тестов запущены, результаты совпали с ожидаемыми.
- Что осталось непонятным: нет.
