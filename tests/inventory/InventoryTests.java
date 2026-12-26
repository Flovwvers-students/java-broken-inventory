package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
    private static final int NEGATIVE_QUANTITY = -5;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";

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

        expectEqual(0, inventory.getSize(), "Initial size");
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

        expectEqual(Optional.empty(), inventory.findByCode("missing"), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon("sword", "Sword", SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(List.of("Attack: Sword", "Drink: Potion"), inventory.useAll(), "First use");
        expectEqual(List.of("Attack: Sword", "Empty: Potion"), inventory.useAll(), "Second use");
        expectEqual(0, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();

        expectEqual(false, inventory.add(null), "Adding null item");
        expectEqual(false, inventory.removeByCode(null), "Removing null code");
        expectEqual(false, inventory.removeByCode("missing"), "Removing absent code");
        expectEqual(0, inventory.getSize(), "Size remains zero");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();
        Item first = new Potion("p1", POTION_NAME, SINGLE_ITEM);
        Item second = new Potion("p2", POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(first), "First item with same name");
        expectEqual(true, inventory.add(second), "Second item with same name");
        expectEqual(2, inventory.getSize(), "Both items stored");
        expectEqual(List.of("p1", "p2"), inventory.listCodes(), "Order of codes");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        Item lower = new Item("item", "Lower", SINGLE_ITEM);
        Item upper = new Item("Item", "Upper", SINGLE_ITEM);

        expectEqual(true, inventory.add(lower), "Lowercase code");
        expectEqual(true, inventory.add(upper), "Uppercase code");
        expectEqual(2, inventory.getSize(), "Different case codes stored separately");
        expectEqual(Optional.of(lower), inventory.findByCode("item"), "Find lowercase");
        expectEqual(Optional.of(upper), inventory.findByCode("Item"), "Find uppercase");
    }

    private static void testClearInventory() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon("sword", "Sword", SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        inventory.clear();
        expectEqual(0, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");

        inventory.clear();
        expectEqual(0, inventory.getSize(), "Size after repeated clear");
    }

    private static void testRemoveAndReAddOrder() {
        Inventory inventory = new Inventory();
        Item first = new Weapon("a", "First", SINGLE_ITEM);
        Item second = new Weapon("b", "Second", SINGLE_ITEM);
        Item third = new Weapon("c", "Third", SINGLE_ITEM);
        inventory.add(first);
        inventory.add(second);
        inventory.add(third);

        expectEqual(true, inventory.removeByCode("a"), "Remove existing code");
        expectEqual(List.of("b", "c"), inventory.listCodes(), "Order after removal");

        expectEqual(true, inventory.add(first), "Re-add removed code");
        expectEqual(List.of("b", "c", "a"), inventory.listCodes(), "Re-added code appears at the end");
    }

    private static void testNegativeQuantity() {
        Item item = new Potion(POTION_CODE, POTION_NAME, NEGATIVE_QUANTITY);
        expectEqual(0, item.getQuantity(), "Negative quantity in constructor");

        item.setQuantity(SINGLE_ITEM);
        item.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(0, item.getQuantity(), "Negative quantity in setter");
    }

    private static void testCodesSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon("sword", "Sword", SINGLE_ITEM));

        List<String> snapshot = inventory.listCodes();
        try {
            snapshot.add("hack");
            throw new AssertionError("Snapshot list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected behavior
        }

        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        expectEqual(List.of("sword"), snapshot, "Snapshot is not affected by add");

        inventory.removeByCode("sword");
        expectEqual(List.of("sword"), snapshot, "Snapshot is not affected by remove");

        inventory.clear();
        expectEqual(List.of("sword"), snapshot, "Snapshot is not affected by clear");
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return 0;
        } catch (AssertionError | RuntimeException failure) {
            System.err.println("FAIL " + name + ": " + failure);
            return 1;
        }
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + ": expected " + expected + ", got " + actual);
        }
    }
}