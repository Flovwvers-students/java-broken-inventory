# Отчёт: сломанный инвентарь

**ФИО:** Бурковский Олег
**Группа:** 33/1

## Найденные ошибки и причины

1. **Повторный код принимается.** `Inventory.add` добавлял любой предмет в `ArrayList`, без проверки дубликатов. Причина: хранилище не индексировано по коду.
2. **Поиск по тексту не работает.** `findByCode` сравнивал коды через `==`. Строка `new String("healing")` и исходная строка — разные объекты, поэтому поиск не находил предмет.
3. **Поиск возвращает `null`.** Метод объявлен как `Optional`, но для отсутствующего кода возвращал `null`. Это ломает вызов `.isPresent()` и подобное.
4. **Зелье не расходуется.** `Potion.use()` не уменьшал количество, поэтому второй вызов говорил `Drink: Potion` вместо `Empty: Potion`.
5. **Список кодов изменяемый.** `listCodes()` возвращал `ArrayList`, поэтому его можно было изменить извне и тем самым испортить состояние.

## Исправления

- `Inventory` хранит предметы в `Map<String, Item>`, реализация `LinkedHashMap`.
- `add` возвращает `false` для `null` и для повторного кода, без изменения состояния.
- `findByCode` сравнивает коды через `equals` (ключи `Map`), возвращает `Optional.ofNullable` и пустой `Optional` для `null`.
- `removeByCode` возвращает `false` для `null` и для отсутствующего кода.
- `listCodes` возвращает `List.copyOf(items.keySet())`: неизменяемый снимок в порядке добавления.
- `Potion.use()` уменьшает количество на 1 при положительном значении, при нуле возвращает `Empty`.
- Публичные сигнатуры и `@Override` сохранены.

## Почему выбрана `LinkedHashMap`

`Map` даёт поиск по коду за среднее константное время и не допускает двух записей с одним ключом. `LinkedHashMap` сохраняет порядок добавления, который требует `listCodes` и `useAll`. При повторном добавлении после удаления предмет оказывается в конце, как и требуется.

## Пустой `Optional` и `null`

`null` означает «значения нет» и при обращении к нему вызывает `NullPointerException`. Пустой `Optional` явно сообщает, что результата нет, и вызывающий код вынужден это проверить через `isPresent()` или `orElse`. Поэтому `findByCode` возвращает `Optional`, а не `null`.

## Снимок кодов

Тест `testCodesSnapshot` проверяет два свойства. Попытка добавить элемент в список даёт `UnsupportedOperationException`. После добавления и после `clear()` старый снимок содержит прежний список `[sword]`, потому что `List.copyOf` создаёт независимую копию.

## Результаты тестов

Сборка `javac -Xlint:all -Werror` без предупреждений. Запуск `InventoryDemo`:

```
[sword, healing]
[Attack: Sword, Drink: Potion]
[Attack: Sword, Empty: Potion]
```

Запуск `InventoryTests` (13 проверок, все `PASS`):

empty inventory, duplicate code, search by text, missing code, use order and potion quantity, null arguments, same name different codes, codes are case-sensitive, remove and clear, re-add goes to the end, negative quantity becomes zero, invalid item arguments, codes list is an immutable snapshot.

До исправлений тесты падали на четырёх проверках: duplicate code, search by text, missing code, use order and potion quantity.
