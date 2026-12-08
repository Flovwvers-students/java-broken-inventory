package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_QUANTITY = 0;
    private static final int EMPTY_SIZE = 0;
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
        failures += runTest("same name and case-sensitive codes", InventoryTests::testDistinctCodes);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("immutable snapshot and clear", InventoryTests::testSnapshotAndClear);
        failures += runTest("item validation and quantity", InventoryTests::testItemValidation);

        if (failures != 0) {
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
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullOperations() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);
        expectEqual(false, inventory.add(null), "Reject null item");
        expectEqual(false, inventory.removeByCode(null), "Reject null removal");
        expectEqual(List.of(POTION_CODE), inventory.listCodes(), "No state changes");
    }

    private static void testDistinctCodes() {
        Inventory inventory = new Inventory();
        String upperCode = "Healing";
        Item lower = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item upper = new Item(upperCode, POTION_NAME, SINGLE_ITEM);
        expectEqual(true, inventory.add(lower), "Add lowercase code");
        expectEqual(true, inventory.add(upper), "Add uppercase code with same name");
        expectEqual(List.of(POTION_CODE, upperCode), inventory.listCodes(), "Codes remain distinct");
        expectEqual(Optional.of(lower), inventory.findByCode(POTION_CODE), "Find lowercase item");
        expectEqual(Optional.of(upper), inventory.findByCode(upperCode), "Find uppercase item");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = new Inventory();
        String otherCode = "shield";
        Item first = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item second = new Item(otherCode, "Shield", SINGLE_ITEM);
        inventory.add(first);
        inventory.add(second);
        expectEqual(true, inventory.removeByCode(new String(POTION_CODE)), "Remove by text");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Item already absent");
        expectEqual(List.of(otherCode), inventory.listCodes(), "Remaining order");
        expectEqual(true, inventory.add(first), "Reinsert old code");
        expectEqual(List.of(otherCode, POTION_CODE), inventory.listCodes(), "Reinsert at end");
    }

    private static void testSnapshotAndClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();
        List<String> expected = List.of(POTION_CODE);
        String otherCode = "ring";
        expectThrows(UnsupportedOperationException.class, () -> snapshot.add(otherCode));
        inventory.add(new Item(otherCode, "Ring", SINGLE_ITEM));
        expectEqual(expected, snapshot, "Snapshot after addition");
        inventory.removeByCode(POTION_CODE);
        expectEqual(expected, snapshot, "Snapshot after removal");
        inventory.clear();
        inventory.clear();
        expectEqual(expected, snapshot, "Snapshot after clear");
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");
        expectEqual(Optional.empty(), inventory.findByCode(otherCode), "Old item absent");
    }

    private static void testItemValidation() {
        int negativeQuantity = -3;
        String validCode = " item ";
        String emptyName = "";
        expectThrows(IllegalArgumentException.class, () -> new Item(null, emptyName, SINGLE_ITEM));
        expectThrows(IllegalArgumentException.class, () -> new Item("", emptyName, SINGLE_ITEM));
        expectThrows(IllegalArgumentException.class, () -> new Item("   ", emptyName, SINGLE_ITEM));
        expectThrows(NullPointerException.class, () -> new Item(validCode, null, SINGLE_ITEM));

        Item item = new Item(validCode, emptyName, negativeQuantity);
        expectEqual(validCode, item.getCode(), "Code is preserved verbatim");
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Constructor clamps negative quantity");
        item.setQuantity(SINGLE_ITEM);
        expectEqual("Item: ", item.use(), "Default item message");
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Use leaves the quantity unchanged");
        item.setQuantity(negativeQuantity);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Setter clamps negative quantity");
    }

    private static void expectThrows(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception)) {
                return;
            }

            throw new AssertionError("Unexpected exception", exception);
        }

        throw new AssertionError("Expected exception: " + expected.getSimpleName());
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
