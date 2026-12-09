package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int POSITIVE_QUANTITY = 5;
    private static final int NEGATIVE_QUANTITY = -1;
    private static final int EMPTY_CONTAINER = 0;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";

    private InventoryTests() {
    }

    public static void main(String[] arguments) {
        int failures = 0;
        failures += runTest("empty inventory", InventoryTests::testEmptyInventory);
        failures += runTest("null and duplicate code", InventoryTests::testNullAndDuplicateCode);
        failures += runTest("search by text", InventoryTests::testSearchByText);
        failures += runTest("missing code", InventoryTests::testMissingCode);
        failures += runTest("use order and potion quantity", InventoryTests::testUseOrderAndPotionQuantity);
        failures += runTest("same name for different codes", InventoryTests::testSameNameDifferentCodes);
        failures += runTest("case sensitive codes", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("remove and order", InventoryTests::testRemoveAndOrder);
        failures += runTest("clear", InventoryTests::testClear);
        failures += runTest("codes snapshot", InventoryTests::testCodesSnapshot);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }

        System.out.println("All inventory tests passed");
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY_CONTAINER, inventory.getSize(), "Initial size");
        expectEqual(List.of(), inventory.listCodes(), "Initial codes");
        expectEqual(List.of(), inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testNullAndDuplicateCode() {
        Inventory inventory = new Inventory();
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item duplicate = new Item(new String(POTION_CODE), "Other item", SINGLE_ITEM);

        expectEqual(true, inventory.add(original), "First insertion");
        expectEqual(false, inventory.add(null), "Null item");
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
        expectEqual(EMPTY_CONTAINER, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();

        expectEqual(true, inventory.add(new Item("first", "Same name", SINGLE_ITEM)), "First code");
        expectEqual(true, inventory.add(new Item("second", "Same name", SINGLE_ITEM)), "Second code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Both items are registered");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        Item upperCase = new Item("Sword", "Upper", SINGLE_ITEM);
        Item lowerCase = new Item(SWORD_CODE, "Lower", SINGLE_ITEM);

        expectEqual(true, inventory.add(upperCase), "Upper case code");
        expectEqual(true, inventory.add(lowerCase), "Lower case code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Codes differ by case");
        expectEqual(Optional.empty(), inventory.findByCode("SWORD"), "Search ignores another case");
    }

    private static void testRemoveAndOrder() {
        Inventory inventory = new Inventory();
        Item first = new Item("first", "First", SINGLE_ITEM);
        Item second = new Item("second", "Second", SINGLE_ITEM);
        Item third = new Item("third", "Third", SINGLE_ITEM);
        inventory.add(first);
        inventory.add(second);
        inventory.add(third);

        expectEqual(true, inventory.removeByCode("second"), "Remove existing code");
        expectEqual(List.of("first", "third"), inventory.listCodes(), "Order after removal");
        expectEqual(false, inventory.removeByCode("second"), "Remove absent code");
        expectEqual(false, inventory.removeByCode(null), "Remove null code");

        inventory.add(second);

        expectEqual(List.of("first", "third", "second"), inventory.listCodes(), "Re-added code goes last");
    }

    private static void testClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Item("first", "First", SINGLE_ITEM));
        inventory.add(new Item("second", "Second", SINGLE_ITEM));

        inventory.clear();
        inventory.clear();

        expectEqual(EMPTY_CONTAINER, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");
    }

    private static void testCodesSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Item("first", "First", SINGLE_ITEM));
        inventory.add(new Item("second", "Second", SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();

        inventory.add(new Item("third", "Third", SINGLE_ITEM));
        expectEqual(List.of("first", "second"), snapshot, "Snapshot after adding");

        inventory.removeByCode("first");
        expectEqual(List.of("first", "second"), snapshot, "Snapshot after removal");

        inventory.clear();
        expectEqual(List.of("first", "second"), snapshot, "Snapshot after clear");

        expectThrows(() -> snapshot.add("fourth"), UnsupportedOperationException.class, "Snapshot is immutable");
    }

    private static void testNegativeQuantity() {
        Item item = new Item("item", "Item", NEGATIVE_QUANTITY);

        expectEqual(EMPTY_CONTAINER, item.getQuantity(), "Negative quantity becomes zero");

        item.setQuantity(NEGATIVE_QUANTITY);

        expectEqual(EMPTY_CONTAINER, item.getQuantity(), "Negative setQuantity becomes zero");

        Potion potion = new Potion(POTION_CODE, POTION_NAME, POSITIVE_QUANTITY);
        potion.setQuantity(NEGATIVE_QUANTITY);

        expectEqual(EMPTY_CONTAINER, potion.getQuantity(), "Empty potion quantity");
        expectEqual("Empty: Potion", potion.use(), "Empty potion message");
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

    private static void expectThrows(ThrowingAction action, Class<? extends Exception> expectedType, String context) {
        try {
            action.run();
        } catch (Exception exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(context + ": expected " + expectedType.getSimpleName()
                    + ", got " + exception.getClass().getSimpleName());
        }

        throw new AssertionError(context + ": expected " + expectedType.getSimpleName());
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}
