package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
    private static final int ZERO_QUANTITY = 0;
    private static final int EMPTY_SIZE = 0;
    private static final int THREE_ITEMS = 3;
    private static final int NEGATIVE_QUANTITY = -5;
    private static final int TEST_SUCCESS = 0;
    private static final int TEST_FAILURE = 1;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String UPPERCASE_WEAPON_CODE = "Sword";
    private static final String FIRST_ITEM_CODE = "first";
    private static final String SECOND_ITEM_CODE = "second";
    private static final String ORDINARY_ITEM_CODE = "ordinary";
    private static final String ORDINARY_ITEM_NAME = "Ordinary item";
    private static final String PADDED_ITEM_CODE = " code ";
    private static final String NEGATIVE_QUANTITY_ITEM_CODE = "negative";
    private static final String NEGATIVE_QUANTITY_ITEM_NAME = "Negative quantity";
    private static final String EMPTY_ITEM_CODE = "";
    private static final String BLANK_ITEM_CODE = "   ";
    private static final String VALID_ITEM_CODE = "valid";
    private static final String SNAPSHOT_ADDITION_CODE = "new";
    private static final String EMPTY_ITEM_NAME = "";
    private static final String MISSING_ITEM_CODE = "missing";
    private static final String EXPECTED_MESSAGE_SEPARATOR = ": expected ";
    private static final String ACTUAL_MESSAGE_SEPARATOR = ", got ";
    private static final List<String> EXPECTED_SAME_NAME_CODES = List.of(
            FIRST_ITEM_CODE,
            SECOND_ITEM_CODE,
            ORDINARY_ITEM_CODE);

    private InventoryTests() {
    }

    public static void main(String[] arguments) {
        int failures = 0;
        failures += runTest("empty inventory", InventoryTests::testEmptyInventory);
        failures += runTest("null item and code", InventoryTests::testNullItemAndCode);
        failures += runTest("same names", InventoryTests::testSameNames);
        failures += runTest("case sensitive codes", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("remove and readd", InventoryTests::testRemoveAndReadd);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("codes snapshot", InventoryTests::testCodesSnapshot);
        failures += runTest("clear inventory", InventoryTests::testClearInventory);
        failures += runTest("duplicate code", InventoryTests::testDuplicateCode);
        failures += runTest("search by text", InventoryTests::testSearchByText);
        failures += runTest("missing code", InventoryTests::testMissingCode);
        failures += runTest("use order and potion quantity", InventoryTests::testUseOrderAndPotionQuantity);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }

        System.out.println("All 12 tests passed.");
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return TEST_SUCCESS;
        } catch (AssertionError | RuntimeException exception) {
            System.err.println("FAIL " + name + ": " + exception);
            return TEST_FAILURE;
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Initial size");
        expectEqual(List.of(), inventory.listCodes(), "Initial codes");
        expectEqual(List.of(), inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testNullItemAndCode() {
        Inventory inventory = new Inventory();

        expectEqual(false, inventory.add(null), "Adding null");
        expectEqual(false, inventory.removeByCode(null), "Removing null");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Searching with null");
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after null operations");
    }

    private static void testSameNames() {
        Inventory inventory = new Inventory();
        Item firstItem = new Item(FIRST_ITEM_CODE, POTION_NAME, SINGLE_ITEM);
        Item secondItem = new Item(SECOND_ITEM_CODE, POTION_NAME, SINGLE_ITEM);
        Item ordinaryItem = new Item(ORDINARY_ITEM_CODE, ORDINARY_ITEM_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(firstItem), "First item");
        expectEqual(true, inventory.add(secondItem), "Second item with the same name");
        expectEqual(true, inventory.add(ordinaryItem), "Ordinary item");
        expectEqual(THREE_ITEMS, inventory.getSize(), "Size with identical names");
        expectEqual("Item: " + ORDINARY_ITEM_NAME, ordinaryItem.use(), "Base item use message");
        expectEqual(EXPECTED_SAME_NAME_CODES, inventory.listCodes(), "Insertion order");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        Item lowercaseItem = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item uppercaseItem = new Weapon(UPPERCASE_WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowercaseItem), "Lowercase code");
        expectEqual(true, inventory.add(uppercaseItem), "Uppercase code");
        expectEqual(Optional.of(lowercaseItem), inventory.findByCode(WEAPON_CODE), "Lowercase search");
        expectEqual(Optional.of(uppercaseItem), inventory.findByCode(UPPERCASE_WEAPON_CODE), "Uppercase search");
    }

    private static void testRemoveAndReadd() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);

        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(true, inventory.removeByCode(WEAPON_CODE), "Removing existing item");
        expectEqual(false, inventory.removeByCode(WEAPON_CODE), "Removing missing item");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after removal");
        expectEqual(Optional.empty(), inventory.findByCode(WEAPON_CODE), "Search after removal");
        expectEqual(List.of(POTION_CODE), inventory.listCodes(), "Codes after removal");
        expectEqual(true, inventory.add(weapon), "Adding removed item");
        expectEqual(List.of(POTION_CODE, WEAPON_CODE), inventory.listCodes(), "Order after readding");
    }

    private static void testNegativeQuantity() {
        Item item = new Item(NEGATIVE_QUANTITY_ITEM_CODE, NEGATIVE_QUANTITY_ITEM_NAME, NEGATIVE_QUANTITY);
        Item emptyNameItem = new Item(PADDED_ITEM_CODE, EMPTY_ITEM_NAME, NEGATIVE_QUANTITY);

        expectEqual(ZERO_QUANTITY, item.getQuantity(), "Negative initial quantity");
        item.setQuantity(SINGLE_ITEM);
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Positive quantity");
        item.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(ZERO_QUANTITY, item.getQuantity(), "Negative quantity after setter");
        expectEqual(PADDED_ITEM_CODE, emptyNameItem.getCode(), "Code is stored without trimming");
        expectEqual(EMPTY_ITEM_NAME, emptyNameItem.getName(), "Empty name is allowed");

        expectThrows(IllegalArgumentException.class,
                () -> new Item(null, POTION_NAME, SINGLE_ITEM), "Null code");
        expectThrows(IllegalArgumentException.class,
                () -> new Item(EMPTY_ITEM_CODE, POTION_NAME, SINGLE_ITEM), "Empty code");
        expectThrows(IllegalArgumentException.class,
                () -> new Item(BLANK_ITEM_CODE, POTION_NAME, SINGLE_ITEM), "Blank code");
        expectThrows(NullPointerException.class,
                () -> new Item(VALID_ITEM_CODE, null, SINGLE_ITEM), "Null name");
    }

    private static void testCodesSnapshot() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        List<String> expectedCodes = List.of(POTION_CODE);

        inventory.add(potion);
        List<String> snapshot = inventory.listCodes();

        expectThrows(UnsupportedOperationException.class,
                () -> snapshot.add(SNAPSHOT_ADDITION_CODE), "Snapshot cannot be modified");
        expectThrows(UnsupportedOperationException.class,
                () -> snapshot.remove(POTION_CODE), "Snapshot cannot remove an item");

        inventory.add(weapon);
        expectEqual(expectedCodes, snapshot, "Snapshot after adding");
        inventory.removeByCode(POTION_CODE);
        expectEqual(expectedCodes, snapshot, "Snapshot after removal");
        inventory.clear();
        expectEqual(expectedCodes, snapshot, "Snapshot after clearing");
    }

    private static void testClearInventory() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);

        inventory.add(potion);
        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clearing");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clearing");
        expectEqual(List.of(), inventory.useAll(), "Messages after clearing");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Search after clearing");

        inventory.clear();
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after repeated clearing");
    }

    private static void testDuplicateCode() {
        Inventory inventory = new Inventory();
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item duplicate = new Item(new String(POTION_CODE), "Other item", SINGLE_ITEM);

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

        expectEqual(Optional.empty(), inventory.findByCode(MISSING_ITEM_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
        expectEqual(false, inventory.removeByCode(MISSING_ITEM_CODE), "Removing an absent code");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        List<String> firstMessages = List.of("Attack: Sword", "Drink: Potion");
        List<String> secondMessages = List.of("Attack: Sword", "Empty: Potion");

        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(firstMessages, inventory.useAll(), "First use");
        expectEqual(secondMessages, inventory.useAll(), "Second use");
        expectEqual(secondMessages, inventory.useAll(), "Third use does not make quantity negative");
        expectEqual(ZERO_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + EXPECTED_MESSAGE_SEPARATOR + expected
                    + ACTUAL_MESSAGE_SEPARATOR + actual);
        }
    }

    private static void expectThrows(
            Class<? extends RuntimeException> expectedType,
            Runnable action,
            String context) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(context + EXPECTED_MESSAGE_SEPARATOR + expectedType.getSimpleName()
                    + ACTUAL_MESSAGE_SEPARATOR + exception.getClass().getSimpleName(), exception);
        }

        throw new AssertionError(context + EXPECTED_MESSAGE_SEPARATOR + expectedType.getSimpleName());
    }
}
