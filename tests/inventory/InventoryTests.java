package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
    private static final int PAIR_SIZE = 2;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";

    private InventoryTests() {
    }

    public static void main(String[] arguments) {
        int failures = 0;
        failures += runTest("empty inventory", InventoryTests::testEmptyInventory);
        failures += runTest("duplicate code", InventoryTests::testDuplicateCode);
        failures += runTest("search by text", InventoryTests::testSearchByText);
        failures += runTest("missing code", InventoryTests::testMissingCode);
        failures += runTest("use order and potion quantity", InventoryTests::testUseOrderAndPotionQuantity);
        failures += runTest("null arguments", InventoryTests::testNullArguments);
        failures += runTest("same name, different codes", InventoryTests::testSameNameDifferentCodes);
        failures += runTest("codes are case-sensitive", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("remove and clear", InventoryTests::testRemoveAndClear);
        failures += runTest("re-add goes to the end", InventoryTests::testReAddGoesToEnd);
        failures += runTest("negative quantity becomes zero", InventoryTests::testNegativeQuantity);
        failures += runTest("invalid item arguments", InventoryTests::testInvalidItemArguments);
        failures += runTest("codes list is an immutable snapshot", InventoryTests::testCodesSnapshot);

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
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(List.of("Attack: Sword", "Drink: Potion"), inventory.useAll(), "First use");
        expectEqual(List.of("Attack: Sword", "Empty: Potion"), inventory.useAll(), "Second use");
        expectEqual(0, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullArguments() {
        Inventory inventory = new Inventory();

        expectEqual(false, inventory.add(null), "Adding null");
        expectEqual(false, inventory.removeByCode(null), "Removing by null code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Searching by null code");
        expectEqual(0, inventory.getSize(), "Size after null operations");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();

        expectEqual(true, inventory.add(new Item("a-1", "Shield", SINGLE_ITEM)), "First item");
        expectEqual(true, inventory.add(new Item("a-2", "Shield", SINGLE_ITEM)), "Second item with same name");
        expectEqual(PAIR_SIZE, inventory.getSize(), "Size with equal names");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        Item lower = new Item(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item upper = new Item("SWORD", SWORD_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(lower), "Lower-case code");
        expectEqual(true, inventory.add(upper), "Upper-case code is a different code");
        expectEqual(PAIR_SIZE, inventory.getSize(), "Size with different case");
        expectEqual(Optional.of(lower), inventory.findByCode(SWORD_CODE), "Lower-case search");
        expectEqual(Optional.empty(), inventory.findByCode("SwOrD"), "Mixed-case search");
    }

    private static void testRemoveAndClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        expectEqual(true, inventory.removeByCode(SWORD_CODE), "Removing an existing code");
        expectEqual(false, inventory.removeByCode(SWORD_CODE), "Removing the same code again");
        expectEqual(false, inventory.removeByCode("missing"), "Removing an absent code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after removal");
        inventory.clear();
        expectEqual(0, inventory.getSize(), "Size after clear");
        inventory.clear();
        expectEqual(0, inventory.getSize(), "Second clear is safe");
    }

    private static void testReAddGoesToEnd() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        inventory.removeByCode(SWORD_CODE);

        expectEqual(true, inventory.add(new Item(SWORD_CODE, SWORD_NAME, SINGLE_ITEM)), "Re-adding after removal");
        expectEqual(List.of(POTION_CODE, SWORD_CODE), inventory.listCodes(), "Re-added item is last");
    }

    private static void testNegativeQuantity() {
        int negativeQuantity = -5;
        int zeroQuantity = 0;
        Item potion = new Potion(POTION_CODE, POTION_NAME, negativeQuantity);

        expectEqual(zeroQuantity, potion.getQuantity(), "Negative constructor quantity");
        potion.setQuantity(negativeQuantity);
        expectEqual(zeroQuantity, potion.getQuantity(), "Negative setQuantity");
        expectEqual("Empty: Potion", potion.use(), "Use of an empty potion");
    }

    private static void testInvalidItemArguments() {
        expectThrows(IllegalArgumentException.class, () -> new Item(null, SWORD_NAME, SINGLE_ITEM),
                "Null code");
        expectThrows(IllegalArgumentException.class, () -> new Item("   ", SWORD_NAME, SINGLE_ITEM),
                "Blank code");
        expectThrows(NullPointerException.class, () -> new Item(SWORD_CODE, null, SINGLE_ITEM),
                "Null name");
    }

    private static void testCodesSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        List<String> before = inventory.listCodes();

        expectThrows(UnsupportedOperationException.class, () -> before.add("extra"),
                "Snapshot must not accept changes");
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        expectEqual(List.of(SWORD_CODE), before, "Snapshot after add");
        inventory.clear();
        expectEqual(List.of(SWORD_CODE), before, "Snapshot after clear");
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

    private static void expectThrows(Class<? extends Throwable> expectedType, Runnable action, String context) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(context + ": unexpected " + exception, exception);
        }

        throw new AssertionError(context + ": no exception was thrown");
    }
}
