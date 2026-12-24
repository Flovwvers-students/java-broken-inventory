package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_SIZE = 0;
    private static final int EMPTY_QUANTITY = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int NEGATIVE_QUANTITY = -1;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String MISSING_CODE = "missing";
    private static final String DUPLICATE_NAME = "Other item";
    private static final String SMALL_POTION_CODE = "healing-small";
    private static final String LARGE_POTION_CODE = "healing-large";
    private static final String UPPER_CASE_CODE = "HEALING";
    private static final String MIXED_CASE_CODE = "Healing";
    private static final String FIRST_CODE = "first";
    private static final String SECOND_CODE = "second";
    private static final String FIRST_NAME = "First";
    private static final String SECOND_NAME = "Second";
    private static final String EXTRA_CODE = "extra";
    private static final String BASE_ITEM_MESSAGE = "Item: " + FIRST_NAME;
    private static final String WEAPON_ATTACK_MESSAGE = "Attack: " + WEAPON_NAME;
    private static final String POTION_DRINK_MESSAGE = "Drink: " + POTION_NAME;
    private static final String POTION_EMPTY_MESSAGE = "Empty: " + POTION_NAME;
    private static final String CODES_AFTER_CLEAR_MESSAGE = "Codes after clear";
    private static final String EXPECTED_PREFIX = ": expected ";
    private static final String ACTUAL_PREFIX = ", got ";

    private InventoryTests() {
    }

    public static void main(String[] arguments) {
        int failures = 0;
        failures += runTest("empty inventory", InventoryTests::testEmptyInventory);
        failures += runTest("item validation", InventoryTests::testItemValidation);
        failures += runTest("base item use", InventoryTests::testBaseItemUse);
        failures += runTest("duplicate code", InventoryTests::testDuplicateCode);
        failures += runTest("search by text", InventoryTests::testSearchByText);
        failures += runTest("missing code", InventoryTests::testMissingCode);
        failures += runTest("null add and remove", InventoryTests::testNullAddAndRemove);
        failures += runTest("same name different codes", InventoryTests::testSameNameDifferentCodes);
        failures += runTest("case-sensitive codes", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("clear inventory", InventoryTests::testClearInventory);
        failures += runTest("remove and re-add", InventoryTests::testRemoveAndReAdd);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("immutable code snapshot", InventoryTests::testCodeSnapshot);
        failures += runTest("use order and potion quantity", InventoryTests::testUseOrderAndPotionQuantity);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Initial size");
        expectEqual(List.of(), inventory.listCodes(), "Initial codes");
        expectEqual(List.of(), inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testItemValidation() {
        expectThrows(IllegalArgumentException.class,
                () -> new Item(null, FIRST_NAME, SINGLE_ITEM), "Null code");
        expectThrows(IllegalArgumentException.class,
                () -> new Item("", FIRST_NAME, SINGLE_ITEM), "Empty code");
        expectThrows(IllegalArgumentException.class,
                () -> new Item("   ", FIRST_NAME, SINGLE_ITEM), "Blank code");
        expectThrows(NullPointerException.class,
                () -> new Item(FIRST_CODE, null, SINGLE_ITEM), "Null name");

        String paddedCode = " " + FIRST_CODE + " ";
        Item paddedItem = new Item(paddedCode, "", SINGLE_ITEM);

        expectEqual(paddedCode, paddedItem.getCode(), "Code is stored as passed");
        expectEqual("", paddedItem.getName(), "Empty name is allowed");
    }

    private static void testBaseItemUse() {
        Item item = new Item(FIRST_CODE, FIRST_NAME, SINGLE_ITEM);

        expectEqual(BASE_ITEM_MESSAGE, item.use(), "Base item use message");
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Base item quantity after use");
    }

    private static void testDuplicateCode() {
        Inventory inventory = new Inventory();
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item duplicate = new Item(new String(POTION_CODE), DUPLICATE_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(original), "First insertion");
        expectEqual(false, inventory.add(duplicate), "Duplicate code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after duplicate");
        expectEqual(Optional.of(original), inventory.findByCode(POTION_CODE), "Original item is kept");
    }

    private static void testSearchByText() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);

        expectEqual(Optional.of(potion), inventory.findByCode(new String(POTION_CODE)), "Search by equal text");
    }

    private static void testMissingCode() {
        Inventory inventory = new Inventory();

        expectEqual(Optional.empty(), inventory.findByCode(MISSING_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);

        expectEqual(false, inventory.add(null), "Add null item");
        expectEqual(false, inventory.removeByCode(null), "Remove using null code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after null operations");
        expectEqual(Optional.of(potion), inventory.findByCode(POTION_CODE), "Item is kept after null operations");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();
        Item firstPotion = new Potion(SMALL_POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item secondPotion = new Potion(LARGE_POTION_CODE, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(firstPotion), "Add first potion");
        expectEqual(true, inventory.add(secondPotion), "Add second potion with the same name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with same names");
        expectEqual(List.of(SMALL_POTION_CODE, LARGE_POTION_CODE), inventory.listCodes(),
                "Different codes are kept");
        expectEqual(Optional.of(firstPotion), inventory.findByCode(SMALL_POTION_CODE), "Find first potion");
        expectEqual(Optional.of(secondPotion), inventory.findByCode(LARGE_POTION_CODE), "Find second potion");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        Item lowerCaseItem = new Item(POTION_CODE, FIRST_NAME, SINGLE_ITEM);
        Item upperCaseItem = new Item(UPPER_CASE_CODE, SECOND_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowerCaseItem), "Add lower-case code");
        expectEqual(true, inventory.add(upperCaseItem), "Add upper-case code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Case-sensitive size");
        expectEqual(Optional.of(lowerCaseItem), inventory.findByCode(POTION_CODE), "Find lower-case code");
        expectEqual(Optional.of(upperCaseItem), inventory.findByCode(UPPER_CASE_CODE), "Find upper-case code");
        expectEqual(Optional.empty(), inventory.findByCode(MIXED_CASE_CODE), "Different case is absent");
    }

    private static void testClearInventory() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), CODES_AFTER_CLEAR_MESSAGE);
        expectEqual(List.of(), inventory.useAll(), "Messages after clear");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Search after clear");

        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after repeated clear");
    }

    private static void testRemoveAndReAdd() {
        Inventory inventory = new Inventory();
        Item first = new Item(FIRST_CODE, FIRST_NAME, SINGLE_ITEM);
        Item second = new Item(SECOND_CODE, SECOND_NAME, SINGLE_ITEM);
        inventory.add(first);
        inventory.add(second);

        expectEqual(true, inventory.removeByCode(FIRST_CODE), "Remove existing code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after removal");
        expectEqual(List.of(SECOND_CODE), inventory.listCodes(), "Remaining order");
        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Remove missing code");
        expectEqual(true, inventory.add(first), "Re-add removed code");
        expectEqual(List.of(SECOND_CODE, FIRST_CODE), inventory.listCodes(), "Re-added code is at the end");
        expectEqual(Optional.of(first), inventory.findByCode(FIRST_CODE), "Find re-added item");
    }

    private static void testNegativeQuantity() {
        Item item = new Item(FIRST_CODE, FIRST_NAME, NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative constructor quantity");

        item.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative setter quantity");

        Item potion = new Potion(POTION_CODE, POTION_NAME, NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Negative potion quantity");
        expectEqual(POTION_EMPTY_MESSAGE, potion.use(), "Empty potion message");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity stays zero");
    }

    private static void testCodeSnapshot() {
        Inventory inventory = new Inventory();
        Item first = new Item(FIRST_CODE, FIRST_NAME, SINGLE_ITEM);
        Item second = new Item(SECOND_CODE, SECOND_NAME, SINGLE_ITEM);
        inventory.add(first);
        List<String> snapshot = inventory.listCodes();

        expectEqual(List.of(FIRST_CODE), snapshot, "Initial snapshot");
        expectUnsupportedOperation(() -> snapshot.add(EXTRA_CODE), "Adding to snapshot");
        expectUnsupportedOperation(() -> snapshot.clear(), "Clearing snapshot");

        inventory.add(second);

        expectEqual(List.of(FIRST_CODE), snapshot, "Snapshot after addition");
        expectEqual(List.of(FIRST_CODE, SECOND_CODE), inventory.listCodes(), "Codes after addition");

        inventory.removeByCode(FIRST_CODE);

        expectEqual(List.of(FIRST_CODE), snapshot, "Snapshot after removal");
        expectEqual(List.of(SECOND_CODE), inventory.listCodes(), "Codes after removal");

        inventory.clear();

        expectEqual(List.of(FIRST_CODE), snapshot, "Snapshot after clear");
        expectEqual(List.of(), inventory.listCodes(), CODES_AFTER_CLEAR_MESSAGE);
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(List.of(WEAPON_ATTACK_MESSAGE, POTION_DRINK_MESSAGE), inventory.useAll(), "First use");
        expectEqual(List.of(WEAPON_ATTACK_MESSAGE, POTION_EMPTY_MESSAGE), inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return 0;
        } catch (AssertionError | RuntimeException exception) {
            System.err.println("FAIL " + name + ": " + exception);
            return 1;
        }
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + EXPECTED_PREFIX + expected + ACTUAL_PREFIX + actual);
        }
    }

    private static void expectThrows(Class<? extends Throwable> expectedType, Runnable action, String context) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(context + EXPECTED_PREFIX + expectedType.getSimpleName()
                    + ACTUAL_PREFIX + exception.getClass().getSimpleName());
        }

        throw new AssertionError(context + EXPECTED_PREFIX + expectedType.getSimpleName());
    }

    private static void expectUnsupportedOperation(Runnable operation, String context) {
        try {
            operation.run();
        } catch (UnsupportedOperationException exception) {
            return;
        }

        throw new AssertionError(context + ": expected UnsupportedOperationException");
    }
}
