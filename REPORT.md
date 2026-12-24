# Отчёт: практика «Сломанный инвентарь»

**ФИО:** Малков Никита (Малков Н. А.)  
**Группа:** 33А

## Исходные проблемы при первом запуске

При запуске стартового кода до правок:
- `InventoryDemo` вывел `[Attack: Sword, Drink: Potion]` дважды, несмотря на начальное количество зелья `1`.
- В `InventoryTests` упали 4 из 5 проверок (`duplicate code`, `search by text`, `missing code`, `use order and potion quantity`), прошла только `empty inventory`.

## Разбор ошибок и внесённые изменения

| Файл / метод | Что было не так | Причина | Как исправлено |
| --- | --- | --- | --- |
| `Potion.use()` | Зелье не расходовалось после применения | При положительном `quantity` не вызывался `setQuantity(...)` | Если `currentQuantity > 0`, уменьшается количество на `1` и возвращается `"Drink: " + getName()`, иначе `"Empty: " + getName()` |
| `Inventory` (хранилище) | Допускались предметы с одинаковыми кодами | Предметы хранились в `ArrayList<Item>` без индекса по коду | Хранилище заменено на `Map<String, Item> itemsByCode = new LinkedHashMap<>()` |
| `Inventory.add(item)` | Возвращал `true` на дубликате и добавлял второй предмет | Отсутствовала проверка наличия ключа | Добавлена проверка `item == null \|\| itemsByCode.containsKey(item.getCode())`, при совпадении возвращается `false` без изменений |
| `Inventory.findByCode(code)` | Не находил строку с новым экземпляром `String` и возвращал `null` при отсутствии | Сравнение через `==` вместо `equals()` и `return null` вместо `Optional.empty()` | Заменено на `Optional.ofNullable(itemsByCode.get(code))` |
| `Inventory.removeByCode(code)` | Работа через линейный обход `List` без явной защиты от `null` | Старая реализация на списке | Добавлена проверка `code == null \|\| !itemsByCode.containsKey(code)`, удаление выполняется через `itemsByCode.remove(code)` |
| `Inventory.listCodes()` | Внешний код мог менять возвращённый список | Возвращался изменяемый `ArrayList` | Возвращается `Collections.unmodifiableList(new ArrayList<>(itemsByCode.keySet()))` |
| `InventoryDemo.java`, `InventoryTests.java` | Нарушения кодстайла (литералы в вызовах и безымянные списки `List.of(...)`) | Стартовые файлы не были приведены к §3 | Тестовые данные и повторяющиеся строки вынесены в константы и именованные переменные, добавлены новые проверки |

## Обоснование решений

### Выбор реализации `Map`

Для хранения пар «код — предмет» выбрана `LinkedHashMap<String, Item>`. В отличие от `HashMap`, она гарантирует обход записей в порядке добавления, а в отличие от `TreeMap` не пересортировывает ключи по алфавиту. При этом сохраняются ключевые свойства `Map`: уникальность кодов, сравнение ключей через `equals()` с учётом регистра, сохранение порядка остальных элементов после удаления и размещение повторно добавленного кода в конце.

### Отличие пустого `Optional` от `null`

`null` — это отсутствие ссылки на объект, поэтому любое обращение к методу через такую ссылку сразу приводит к `NullPointerException`. `Optional.empty()` — это существующий объект-контейнер без значения внутри. Он делает возможное отсутствие результата частью типа возвращаемого значения и позволяет вызывающему коду безопасно обрабатывать пустой случай через `isEmpty()`, `isPresent()` или `orElse(...)`.

### Проверка снимка кодов в тестах

В `testListCodesSnapshot` проверяются обе части контракта снимка:
- **Защита от изменений:** при попытке вызвать `snapshot.add(...)` и `snapshot.remove(...)` перехватывается `UnsupportedOperationException`, что фиксируется булевыми флагами `addBlocked` и `removeBlocked`.
- **Независимость от состояния инвентаря:** после создания снимка в инвентарь добавляется новый предмет, удаляется один из прежних и вызывается `clear()`, после чего проверяется, что содержимое `snapshot` осталось неизменным (`[axe, mana]`). Это работает потому, что `new ArrayList<>(itemsByCode.keySet())` копирует ключи в отдельный список до оборачивания в `Collections.unmodifiableList(...)`, а не оборачивает живое представление `keySet()`.

## Проверка и вывод программ

Команды:

```sh
javac --release 21 -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d out -sourcepath src src/inventory/InventoryDemo.java tests/inventory/InventoryTests.java
java -cp out inventory.InventoryDemo
java -cp out inventory.InventoryTests
```

Результат `InventoryDemo`:

```text
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

Результат `InventoryTests` (11 из 11):

```text
PASS empty inventory
PASS duplicate code
PASS search by text
PASS missing code
PASS use order and potion quantity
PASS null arguments
PASS shared names and case sensitivity
PASS removal reinsertion and clear
PASS negative quantity and multi dose
PASS item constructor validation
PASS listCodes snapshot behavior
```
