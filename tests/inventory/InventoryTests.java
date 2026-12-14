package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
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
        failures += runTest("case sensitivity", InventoryTests::testCaseSensitivity);
        failures += runTest("clear", InventoryTests::testClear);
        failures += runTest("remove and re-add", InventoryTests::testRemoveAndReAdd);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("code snapshot", InventoryTests::testCodeSnapshot);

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
        expectEqual(false, inventory.add(null), "Add null");
        expectEqual(false, inventory.removeByCode(null), "Remove null");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();
        Item item1 = new Item("code1", "SameName", SINGLE_ITEM);
        Item item2 = new Item("code2", "SameName", SINGLE_ITEM);
        expectEqual(true, inventory.add(item1), "Add first");
        expectEqual(true, inventory.add(item2), "Add second");
        expectEqual(2, inventory.getSize(), "Size with same names");
    }

    private static void testCaseSensitivity() {
        Inventory inventory = new Inventory();
        Item item1 = new Item("Code", "Name", SINGLE_ITEM);
        Item item2 = new Item("code", "Name", SINGLE_ITEM);
        expectEqual(true, inventory.add(item1), "Add uppercase");
        expectEqual(true, inventory.add(item2), "Add lowercase");
        expectEqual(2, inventory.getSize(), "Case sensitive size");
    }

    private static void testClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Item("c1", "n1", SINGLE_ITEM));
        inventory.clear();
        expectEqual(0, inventory.getSize(), "Size after clear");
        inventory.clear();
        expectEqual(0, inventory.getSize(), "Size after double clear");
    }

    private static void testRemoveAndReAdd() {
        Inventory inventory = new Inventory();
        Item item = new Item("c1", "n1", SINGLE_ITEM);
        inventory.add(item);
        inventory.removeByCode("c1");
        inventory.add(item);
        expectEqual(List.of("c1"), inventory.listCodes(), "Re-added at the end");
    }

    private static void testNegativeQuantity() {
        Item item = new Item("c1", "n1", -5);
        expectEqual(0, item.getQuantity(), "Negative quantity in constructor");
        item.setQuantity(-10);
        expectEqual(0, item.getQuantity(), "Negative quantity in setter");
    }

    private static void testCodeSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Item("c1", "n1", SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();

        boolean threwException = false;
        try {
            snapshot.add("c2");
        } catch (UnsupportedOperationException exception) {
            threwException = true;
        }
        if (!threwException) {
            throw new AssertionError("Snapshot should be immutable");
        }

        inventory.add(new Item("c2", "n2", SINGLE_ITEM));
        expectEqual(List.of("c1"), snapshot, "Snapshot unchanged after add");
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