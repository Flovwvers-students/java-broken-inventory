package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_QUANTITY = 0;
    private static final int EMPTY_INVENTORY_SIZE = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int PASSED = 0;
    private static final int FAILED = 1;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final String SCROLL_CODE = "scroll";
    private static final String SCROLL_NAME = "Scroll";
    private static final String SWORD_MESSAGE = "Attack: Sword";
    private static final String DRINK_MESSAGE = "Drink: Potion";
    private static final String EMPTY_MESSAGE = "Empty: Potion";
    private static final String ABSENT_CODE = "missing";
    private static final String MISMATCH_FORMAT = "%s: expected %s, got %s";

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
        failures += runTest("case and identical names", InventoryTests::testCaseAndIdenticalNames);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("snapshot across changes", InventoryTests::testSnapshotAcrossChanges);
        failures += runTest("clear", InventoryTests::testClear);
        failures += runTest("item validation", InventoryTests::testItemValidation);
        failures += runTest("quantity and one use per item", InventoryTests::testQuantityAndOneUsePerItem);

        if (failures != PASSED) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return PASSED;
        } catch (AssertionError | RuntimeException exception) {
            System.err.println("FAIL " + name + ": " + exception);
            return FAILED;
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();
        List<String> emptyList = List.of();
        expectEqual(EMPTY_INVENTORY_SIZE, inventory.getSize(), "Initial size");
        expectEqual(emptyList, inventory.listCodes(), "Initial codes");
        expectEqual(emptyList, inventory.useAll(), "Messages for an empty inventory");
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

        expectEqual(Optional.empty(), inventory.findByCode(ABSENT_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        List<String> expectedFirstUse = List.of(SWORD_MESSAGE, DRINK_MESSAGE);
        List<String> expectedSecondUse = List.of(SWORD_MESSAGE, EMPTY_MESSAGE);
        expectEqual(expectedFirstUse, inventory.useAll(), "First use");
        expectEqual(expectedSecondUse, inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullOperations() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        inventory.add(weapon);

        List<String> originalCodes = List.of(SWORD_CODE);
        expectEqual(false, inventory.add(null), "Null insertion");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Null search in a non-empty inventory");
        expectEqual(false, inventory.removeByCode(null), "Null removal");
        expectEqual(originalCodes, inventory.listCodes(), "Null operations leave entries unchanged");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Null operations leave size unchanged");
    }

    private static void testCaseAndIdenticalNames() {
        Inventory inventory = new Inventory();
        String capitalizedCode = "Sword";
        Item lowerCase = new Item(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item upperCase = new Item(capitalizedCode, SWORD_NAME, SINGLE_ITEM);

        List<String> expectedCodes = List.of(SWORD_CODE, capitalizedCode);
        expectEqual(true, inventory.add(lowerCase), "Lower-case code accepted");
        expectEqual(true, inventory.add(upperCase), "Different case and same name accepted");
        expectEqual(expectedCodes, inventory.listCodes(), "Both codes kept in order");
        expectEqual(Optional.of(lowerCase), inventory.findByCode(SWORD_CODE), "Original lower-case item");
        expectEqual(Optional.of(upperCase), inventory.findByCode(capitalizedCode), "Original mixed-case item");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(new Item(SCROLL_CODE, SCROLL_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        List<String> expectedAfterRemoval = List.of(SCROLL_CODE, POTION_CODE);
        expectEqual(false, inventory.removeByCode(ABSENT_CODE), "Absent removal");
        expectEqual(true, inventory.removeByCode(new String(SWORD_CODE)), "Remove by equal text");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size after removal");
        expectEqual(Optional.empty(), inventory.findByCode(SWORD_CODE), "Removed item no longer found");
        expectEqual(expectedAfterRemoval, inventory.listCodes(), "Relative order after removal");

        List<String> expectedAfterReinsertion = List.of(SCROLL_CODE, POTION_CODE, SWORD_CODE);
        expectEqual(true, inventory.add(weapon), "Add the removed code again");
        expectEqual(expectedAfterReinsertion, inventory.listCodes(), "Reinserted code goes last");
    }

    private static void testSnapshotAcrossChanges() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        List<String> snapshot = inventory.listCodes();
        List<String> expectedCodes = List.of(SWORD_CODE, POTION_CODE);
        expectException(UnsupportedOperationException.class, () -> snapshot.add(SCROLL_CODE), "Snapshot is read-only");
        inventory.add(new Item(SCROLL_CODE, SCROLL_NAME, SINGLE_ITEM));
        expectEqual(expectedCodes, snapshot, "Old snapshot unaffected by add");
        inventory.removeByCode(SWORD_CODE);
        expectEqual(expectedCodes, snapshot, "Old snapshot unaffected by remove");
        inventory.clear();
        expectEqual(expectedCodes, snapshot, "Old snapshot unaffected by clear");
    }

    private static void testClear() {
        Inventory inventory = new Inventory();
        Item item = new Item(SCROLL_CODE, SCROLL_NAME, SINGLE_ITEM);
        inventory.add(item);
        inventory.clear();
        inventory.clear();

        List<String> emptyList = List.of();
        expectEqual(EMPTY_INVENTORY_SIZE, inventory.getSize(), "Size after clearing twice");
        expectEqual(emptyList, inventory.listCodes(), "Codes after clearing");
        expectEqual(emptyList, inventory.useAll(), "Use after clearing");
        expectEqual(Optional.empty(), inventory.findByCode(SCROLL_CODE), "Cleared item not found");
        expectEqual(true, inventory.add(item), "The cleared code is free");
    }

    private static void testItemValidation() {
        String emptyText = "";
        String blankCode = "\t ";
        String surroundedCode = " scroll ";
        expectException(IllegalArgumentException.class, () -> new Item(null, SCROLL_NAME, SINGLE_ITEM), "Null code");
        expectException(IllegalArgumentException.class,
                () -> new Item(emptyText, SCROLL_NAME, SINGLE_ITEM), "Empty code");
        expectException(IllegalArgumentException.class,
                () -> new Item(blankCode, SCROLL_NAME, SINGLE_ITEM), "Blank code");
        expectException(NullPointerException.class, () -> new Item(SCROLL_CODE, null, SINGLE_ITEM), "Null name");

        Inventory inventory = new Inventory();
        Item item = new Item(surroundedCode, emptyText, SINGLE_ITEM);
        inventory.add(item);
        expectEqual(surroundedCode, item.getCode(), "Nonblank code unchanged");
        expectEqual(emptyText, item.getName(), "Empty name accepted");
        expectEqual(Optional.of(item), inventory.findByCode(surroundedCode), "Untrimmed code can be found");
        expectEqual(Optional.empty(), inventory.findByCode(SCROLL_CODE), "Trimmed code is not substituted");
    }

    private static void testQuantityAndOneUsePerItem() {
        int negativeQuantity = -3;
        Item scroll = new Item(SCROLL_CODE, SCROLL_NAME, negativeQuantity);
        expectEqual(EMPTY_QUANTITY, scroll.getQuantity(), "Negative constructor quantity is replaced with zero");
        scroll.setQuantity(TWO_ITEMS);
        scroll.setQuantity(negativeQuantity);
        expectEqual(EMPTY_QUANTITY, scroll.getQuantity(), "Negative setter quantity is replaced with zero");
        scroll.setQuantity(TWO_ITEMS);

        Item potion = new Potion(POTION_CODE, POTION_NAME, TWO_ITEMS);
        Inventory inventory = new Inventory();
        inventory.add(scroll);
        inventory.add(potion);

        String scrollMessage = "Item: Scroll";
        List<String> expectedMessages = List.of(scrollMessage, DRINK_MESSAGE);
        expectEqual(expectedMessages, inventory.useAll(), "Each item produces its own message");
        expectEqual(TWO_ITEMS, scroll.getQuantity(), "Ordinary item is not consumed");
        expectEqual(SINGLE_ITEM, potion.getQuantity(), "Potion loses one dose, not two");
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(MISMATCH_FORMAT.formatted(context, expected, actual));
        }
    }

    private static void expectException(Class<? extends RuntimeException> expected, Runnable action, String context) {
        try {
            action.run();
        } catch (IllegalArgumentException | NullPointerException | UnsupportedOperationException exception) {
            expectEqual(expected, exception.getClass(), context);
            return;
        }

        throw new AssertionError(MISMATCH_FORMAT.formatted(context, expected.getSimpleName(), "success"));
    }
}
