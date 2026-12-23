package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String ATTACK_MESSAGE = "Attack: Sword";
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String MISSING_CODE = "missing";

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
        failures += runTest("case sensitive codes and equal names", InventoryTests::testDistinctCodes);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("clear", InventoryTests::testClear);
        failures += runTest("immutable snapshot", InventoryTests::testSnapshot);
        failures += runTest("item validation and quantity", InventoryTests::testItemValidation);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY, inventory.getSize(), "Initial size");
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
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        List<String> firstUseMessages = List.of(ATTACK_MESSAGE, "Drink: Potion");
        List<String> secondUseMessages = List.of(ATTACK_MESSAGE, "Empty: Potion");
        expectEqual(firstUseMessages, inventory.useAll(), "First use");
        expectEqual(secondUseMessages, inventory.useAll(), "Second use");
        expectEqual(EMPTY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullOperations() {
        Inventory inventory = new Inventory();
        Item item = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(item);

        expectEqual(false, inventory.add(null), "Reject null item");
        expectEqual(false, inventory.removeByCode(null), "Reject null removal");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Existing entries stay intact");
    }

    private static void testDistinctCodes() {
        Inventory inventory = new Inventory();
        String uppercaseCode = "HEALING";
        Item first = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item second = new Item(uppercaseCode, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(first), "Insert lower case code");
        expectEqual(true, inventory.add(second), "Insert upper case code with the same name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Distinct codes count");
        expectEqual(Optional.of(first), inventory.findByCode(POTION_CODE), "Find lower case code");
        expectEqual(Optional.of(second), inventory.findByCode(uppercaseCode), "Find upper case code");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));

        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Removal of missing item");
        expectEqual(true, inventory.removeByCode(new String(POTION_CODE)), "Remove by matching text");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Search after removal");
        expectEqual(true, inventory.add(potion), "Reinsert removed item");
        List<String> expectedCodes = List.of(WEAPON_CODE, POTION_CODE);
        expectEqual(expectedCodes, inventory.listCodes(), "Reinserted item appears at the end");
    }

    private static void testClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        inventory.clear();
        inventory.clear();

        expectEqual(EMPTY, inventory.getSize(), "Size after repeated clear");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Old item is gone");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");
        expectEqual(List.of(), inventory.useAll(), "Messages after clear");
    }

    private static void testSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();
        List<String> originalCodes = List.of(POTION_CODE);

        expectThrows(UnsupportedOperationException.class, () -> snapshot.add(WEAPON_CODE));
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        expectEqual(originalCodes, snapshot, "Old snapshot after insertion");
        inventory.removeByCode(POTION_CODE);
        expectEqual(originalCodes, snapshot, "Old snapshot after removal");
        inventory.clear();
        expectEqual(originalCodes, snapshot, "Old snapshot after clear");
    }

    private static void testItemValidation() {
        int negativeQuantity = -3;
        String codeWithSpaces = "  code  ";
        String blankCode = "\u2003\t";
        String emptyText = "";
        Item item = new Item(codeWithSpaces, emptyText, negativeQuantity);

        expectThrows(IllegalArgumentException.class, () -> new Item(null, POTION_NAME, SINGLE_ITEM));
        expectThrows(IllegalArgumentException.class, () -> new Item(emptyText, POTION_NAME, SINGLE_ITEM));
        expectThrows(IllegalArgumentException.class, () -> new Item(blankCode, POTION_NAME, SINGLE_ITEM));
        expectThrows(NullPointerException.class, () -> new Item(POTION_CODE, null, SINGLE_ITEM));
        expectEqual(codeWithSpaces, item.getCode(), "Code is stored as supplied");
        expectEqual(EMPTY, item.getQuantity(), "Negative constructor quantity");
        item.setQuantity(SINGLE_ITEM);
        expectEqual("Item: ", item.use(), "Base item with an empty name");
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Base item keeps its quantity");
        item.setQuantity(negativeQuantity);
        expectEqual(EMPTY, item.getQuantity(), "Negative setter quantity");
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

        throw new AssertionError("Expected " + expected.getSimpleName());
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
