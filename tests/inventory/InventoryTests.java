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
        failures += runTest("null operations", InventoryTests::testNullOperations);
        failures += runTest("case and same names", InventoryTests::testCaseAndSameNames);
        failures += runTest("removal and reinsertion", InventoryTests::testRemovalAndReinsertion);
        failures += runTest("snapshot and clear", InventoryTests::testSnapshotAndClear);
        failures += runTest("quantity and constructor", InventoryTests::testQuantityAndConstructor);
        failures += runTest("base item behavior", InventoryTests::testBaseItem);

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

    private static void testNullOperations() {
        Inventory inventory = new Inventory();
        Item item = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(item);

        expectEqual(false, inventory.add(null), "Null insertion");
        expectEqual(false, inventory.removeByCode(null), "Null removal");
        expectEqual(false, inventory.removeByCode("missing"), "Missing removal");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size unchanged");
    }

    private static void testCaseAndSameNames() {
        Inventory inventory = new Inventory();
        String uppercaseCode = "HEALING";
        Item lower = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item upper = new Item(uppercaseCode, POTION_NAME, SINGLE_ITEM);
        int expectedSize = 2;

        expectEqual(true, inventory.add(lower), "Lowercase");
        expectEqual(true, inventory.add(upper), "Uppercase");
        expectEqual(expectedSize, inventory.getSize(), "Same name, different code");
        expectEqual(Optional.of(lower), inventory.findByCode(POTION_CODE), "Lowercase search");
        expectEqual(Optional.of(upper), inventory.findByCode(uppercaseCode), "Uppercase search");
    }

    private static void testRemovalAndReinsertion() {
        Inventory inventory = new Inventory();
        String secondCode = "second";
        String thirdCode = "third";
        Item first = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item second = new Item(secondCode, POTION_NAME, SINGLE_ITEM);
        Item third = new Item(thirdCode, POTION_NAME, SINGLE_ITEM);
        inventory.add(first);
        inventory.add(second);
        inventory.add(third);

        expectEqual(true, inventory.removeByCode(POTION_CODE), "Remove first");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Remove again");
        expectEqual(List.of(secondCode, thirdCode), inventory.listCodes(), "Remaining order");
        expectEqual(true, inventory.add(first), "Insert again");
        expectEqual(List.of(secondCode, thirdCode, POTION_CODE), inventory.listCodes(), "Reinserted last");
    }

    private static void testSnapshotAndClear() {
        Inventory inventory = new Inventory();
        Item first = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        String secondCode = "second";
        Item second = new Item(secondCode, POTION_NAME, SINGLE_ITEM);
        inventory.add(first);
        List<String> snapshot = inventory.listCodes();

        try {
            snapshot.add(secondCode);
            throw new AssertionError("Snapshot must be immutable");
        } catch (UnsupportedOperationException exception) {
            expectEqual(List.of(POTION_CODE), snapshot, "Snapshot not changed");
        }

        inventory.add(second);
        inventory.removeByCode(POTION_CODE);
        expectEqual(List.of(POTION_CODE), snapshot, "Old snapshot remains after mutation");

        inventory.clear();
        inventory.clear();
        expectEqual(0, inventory.getSize(), "Clear");
        expectEqual(List.of(), inventory.listCodes(), "Empty codes");
        expectEqual(List.of(POTION_CODE), snapshot, "Old snapshot remains after clear");
    }

    private static void testQuantityAndConstructor() {
        int negativeQuantity = -3;
        Item item = new Item(POTION_CODE, "", negativeQuantity);
        expectEqual("", item.getName(), "Empty name accepted");
        expectEqual(0, item.getQuantity(), "Negative constructor quantity");
        item.setQuantity(negativeQuantity);
        expectEqual(0, item.getQuantity(), "Negative setter quantity");

        String spacedCode = " healing ";
        Item spaced = new Item(spacedCode, POTION_NAME, SINGLE_ITEM);
        expectEqual(spacedCode, spaced.getCode(), "Code stored unchanged");
        expectIllegalCode(null);
        expectIllegalCode("");
        expectIllegalCode("   ");

        try {
            new Item(POTION_CODE, null, SINGLE_ITEM);
            throw new AssertionError("Null name must be rejected");
        } catch (NullPointerException exception) {
            expectEqual(true, true, "Null name rejected");
        }
    }

    private static void expectIllegalCode(String code) {
        try {
            new Item(code, POTION_NAME, SINGLE_ITEM);
            throw new AssertionError("Invalid code accepted");
        } catch (IllegalArgumentException exception) {
            expectEqual(true, true, "Invalid code rejected");
        }
    }

    private static void testBaseItem() {
        Item item = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        expectEqual("Item: Potion", item.use(), "Base use");
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Base quantity unchanged");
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
