package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_QUANTITY = 0;
    private static final int EMPTY_SIZE = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int NEGATIVE_QUANTITY = -5;

    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final String ATTACK_SWORD = "Attack: Sword";

    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String DRINK_POTION = "Drink: Potion";
    private static final String EMPTY_POTION = "Empty: Potion";

    private static final String MISSING_CODE = "missing";
    private static final String FIRST_POTION_CODE = "p1";
    private static final String SECOND_POTION_CODE = "p2";
    private static final String LOWER_CODE = "item";
    private static final String UPPER_CODE = "Item";
    private static final String CODE_A = "a";
    private static final String CODE_B = "b";
    private static final String CODE_C = "c";

    private InventoryTests() {
    }

    public static void main(String[] arguments) {
        int failures = 0;
        failures += runTest("empty inventory", InventoryTests::testEmptyInventory);
        failures += runTest("duplicate code", InventoryTests::testDuplicateCode);
        failures += runTest("search by text", InventoryTests::testSearchByText);
        failures += runTest("missing code", InventoryTests::testMissingCode);
        failures += runTest("use order and potion quantity", InventoryTests::testUseOrderAndPotionQuantity);
        failures += runTest("null add and remove", InventoryTests::testNullAddAndRemove);
        failures += runTest("same name different codes", InventoryTests::testSameNameDifferentCodes);
        failures += runTest("case sensitive codes", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("clear inventory", InventoryTests::testClearInventory);
        failures += runTest("remove and re-add order", InventoryTests::testRemoveAndReAddOrder);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("codes snapshot", InventoryTests::testCodesSnapshot);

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

        expectEqual(Optional.empty(), inventory.findByCode(MISSING_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        List<String> firstUseMessages = List.of(ATTACK_SWORD, DRINK_POTION);
        List<String> secondUseMessages = List.of(ATTACK_SWORD, EMPTY_POTION);

        expectEqual(firstUseMessages, inventory.useAll(), "First use");
        expectEqual(secondUseMessages, inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();

        expectEqual(false, inventory.add(null), "Adding null item");
        expectEqual(false, inventory.removeByCode(null), "Removing null code");
        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Removing absent code");
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size remains zero");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();
        Item first = new Potion(FIRST_POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item second = new Potion(SECOND_POTION_CODE, POTION_NAME, SINGLE_ITEM);
        List<String> expectedCodes = List.of(FIRST_POTION_CODE, SECOND_POTION_CODE);

        expectEqual(true, inventory.add(first), "First item with same name");
        expectEqual(true, inventory.add(second), "Second item with same name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Both items stored");
        expectEqual(expectedCodes, inventory.listCodes(), "Order of codes");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        Item lower = new Item(LOWER_CODE, "Lower", SINGLE_ITEM);
        Item upper = new Item(UPPER_CODE, "Upper", SINGLE_ITEM);

        expectEqual(true, inventory.add(lower), "Lowercase code");
        expectEqual(true, inventory.add(upper), "Uppercase code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Different case codes stored separately");
        expectEqual(Optional.of(lower), inventory.findByCode(LOWER_CODE), "Find lowercase");
        expectEqual(Optional.of(upper), inventory.findByCode(UPPER_CODE), "Find uppercase");
    }

    private static void testClearInventory() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        inventory.clear();
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");

        inventory.clear();
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after repeated clear");
    }

    private static void testRemoveAndReAddOrder() {
        Inventory inventory = new Inventory();
        Item first = new Weapon(CODE_A, "First", SINGLE_ITEM);
        Item second = new Weapon(CODE_B, "Second", SINGLE_ITEM);
        Item third = new Weapon(CODE_C, "Third", SINGLE_ITEM);
        List<String> expectedAfterRemoval = List.of(CODE_B, CODE_C);
        List<String> expectedAfterReAdd = List.of(CODE_B, CODE_C, CODE_A);

        inventory.add(first);
        inventory.add(second);
        inventory.add(third);

        expectEqual(true, inventory.removeByCode(CODE_A), "Remove existing code");
        expectEqual(expectedAfterRemoval, inventory.listCodes(), "Order after removal");

        expectEqual(true, inventory.add(first), "Re-add removed code");
        expectEqual(expectedAfterReAdd, inventory.listCodes(), "Re-added code appears at the end");
    }

    private static void testNegativeQuantity() {
        Item item = new Potion(POTION_CODE, POTION_NAME, NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative quantity in constructor");

        item.setQuantity(SINGLE_ITEM);
        item.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative quantity in setter");
    }

    private static void testCodesSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));

        List<String> snapshot = inventory.listCodes();
        List<String> expectedSnapshot = List.of(SWORD_CODE);
        boolean exceptionThrown = false;

        try {
            snapshot.add("hack");
        } catch (UnsupportedOperationException exception) {
            exceptionThrown = true;
        }

        expectEqual(true, exceptionThrown, "Snapshot list must be unmodifiable");

        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        expectEqual(expectedSnapshot, snapshot, "Snapshot is not affected by add");

        inventory.removeByCode(SWORD_CODE);
        expectEqual(expectedSnapshot, snapshot, "Snapshot is not affected by remove");

        inventory.clear();
        expectEqual(expectedSnapshot, snapshot, "Snapshot is not affected by clear");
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
            throw new AssertionError(context + ": expected " + expected + ", got " + actual);
        }
    }
}