package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_SIZE = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int THREE_ITEMS = 3;
    private static final int NEGATIVE_INITIAL_QUANTITY = -5;
    private static final int NEGATIVE_UPDATED_QUANTITY = -3;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";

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
        failures += runTest(
                "same name different codes and case sensitivity",
                InventoryTests::testSameNameDifferentCodesAndCaseSensitivity
        );
        failures += runTest("remove readd and clear", InventoryTests::testRemoveReaddAndClear);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("list codes snapshot", InventoryTests::testListCodesSnapshot);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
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

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();
        List<String> expectedEmptyList = List.of();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Initial size");
        expectEqual(expectedEmptyList, inventory.listCodes(), "Initial codes");
        expectEqual(expectedEmptyList, inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testDuplicateCode() {
        Inventory inventory = new Inventory();
        String otherItemName = "Other item";
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item duplicate = new Item(new String(POTION_CODE), otherItemName, SINGLE_ITEM);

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
        String missingCode = "missing";

        expectEqual(Optional.empty(), inventory.findByCode(missingCode), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        List<String> expectedFirstUse = List.of("Attack: Sword", "Drink: Potion");
        List<String> expectedSecondUse = List.of("Attack: Sword", "Empty: Potion");

        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(expectedFirstUse, inventory.useAll(), "First use");
        expectEqual(expectedSecondUse, inventory.useAll(), "Second use");
        expectEqual(EMPTY_SIZE, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();
        String absentCode = "unknown";
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);

        expectEqual(false, inventory.add(null), "Adding null item");
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after adding null");
        expectEqual(false, inventory.removeByCode(null), "Removing null code");

        inventory.add(potion);

        expectEqual(false, inventory.removeByCode(absentCode), "Removing absent code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size remains after removing absent code");
    }

    private static void testSameNameDifferentCodesAndCaseSensitivity() {
        Inventory inventory = new Inventory();
        String sharedName = "Magic Scroll";
        String lowerCaseCode = "scroll";
        String upperCaseCode = "SCROLL";
        String anotherCode = "scroll-alt";
        Item firstItem = new Item(lowerCaseCode, sharedName, SINGLE_ITEM);
        Item secondItem = new Item(upperCaseCode, sharedName, SINGLE_ITEM);
        Item thirdItem = new Item(anotherCode, sharedName, SINGLE_ITEM);
        List<String> expectedCodes = List.of(lowerCaseCode, upperCaseCode, anotherCode);

        expectEqual(true, inventory.add(firstItem), "Add lowercase code");
        expectEqual(true, inventory.add(secondItem), "Add uppercase code");
        expectEqual(true, inventory.add(thirdItem), "Add second code with same name");
        expectEqual(THREE_ITEMS, inventory.getSize(), "All three items registered");
        expectEqual(Optional.of(firstItem), inventory.findByCode(lowerCaseCode), "Find lowercase code");
        expectEqual(Optional.of(secondItem), inventory.findByCode(upperCaseCode), "Find uppercase code");
        expectEqual(Optional.of(thirdItem), inventory.findByCode(anotherCode), "Find alternate code");
        expectEqual(expectedCodes, inventory.listCodes(), "Insertion order preserved");
    }

    private static void testRemoveReaddAndClear() {
        Inventory inventory = new Inventory();
        String firstCode = "alpha";
        String secondCode = "beta";
        String thirdCode = "gamma";
        Item firstItem = new Weapon(firstCode, WEAPON_NAME, SINGLE_ITEM);
        Item secondItem = new Potion(secondCode, POTION_NAME, SINGLE_ITEM);
        Item thirdItem = new Item(thirdCode, WEAPON_NAME, SINGLE_ITEM);
        List<String> expectedAfterRemove = List.of(firstCode, thirdCode);
        List<String> expectedAfterReadd = List.of(firstCode, thirdCode, secondCode);
        List<String> expectedEmptyList = List.of();

        inventory.add(firstItem);
        inventory.add(secondItem);
        inventory.add(thirdItem);

        expectEqual(true, inventory.removeByCode(secondCode), "Remove middle item");
        expectEqual(false, inventory.removeByCode(secondCode), "Repeat remove returns false");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size after removal");
        expectEqual(expectedAfterRemove, inventory.listCodes(), "Order after middle removal");
        expectEqual(Optional.empty(), inventory.findByCode(secondCode), "Removed item not found");

        expectEqual(true, inventory.add(secondItem), "Re-add removed code");
        expectEqual(expectedAfterReadd, inventory.listCodes(), "Re-added code appears at the end");

        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(expectedEmptyList, inventory.listCodes(), "Codes after clear");
        expectEqual(expectedEmptyList, inventory.useAll(), "UseAll after clear");

        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Repeated clear is safe");
    }

    private static void testNegativeQuantity() {
        Potion potion = new Potion(POTION_CODE, POTION_NAME, NEGATIVE_INITIAL_QUANTITY);
        Weapon weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, NEGATIVE_INITIAL_QUANTITY);

        expectEqual(EMPTY_SIZE, potion.getQuantity(), "Negative constructor quantity clamped to zero");
        expectEqual("Empty: " + POTION_NAME, potion.use(), "Potion with zero quantity returns Empty");
        expectEqual(EMPTY_SIZE, potion.getQuantity(), "Potion quantity stays zero");

        potion.setQuantity(NEGATIVE_UPDATED_QUANTITY);

        expectEqual(EMPTY_SIZE, potion.getQuantity(), "Negative setQuantity clamped to zero");
        expectEqual(EMPTY_SIZE, weapon.getQuantity(), "Weapon negative quantity clamped to zero");
        expectEqual("Attack: " + WEAPON_NAME, weapon.use(), "Weapon use message");
        expectEqual(EMPTY_SIZE, weapon.getQuantity(), "Weapon quantity stays zero");
    }

    private static void testListCodesSnapshot() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        List<String> expectedInitialSnapshot = List.of(WEAPON_CODE);

        inventory.add(weapon);
        List<String> snapshot = inventory.listCodes();

        expectUnsupportedOnMutation(snapshot);

        inventory.add(potion);

        expectEqual(expectedInitialSnapshot, snapshot, "Snapshot unchanged after add");

        inventory.removeByCode(WEAPON_CODE);

        expectEqual(expectedInitialSnapshot, snapshot, "Snapshot unchanged after remove");

        inventory.clear();

        expectEqual(expectedInitialSnapshot, snapshot, "Snapshot unchanged after clear");
    }

    private static void expectUnsupportedOnMutation(List<String> snapshot) {
        String extraCode = "extra";
        boolean threwOnAdd = false;

        try {
            snapshot.add(extraCode);
        } catch (UnsupportedOperationException exception) {
            threwOnAdd = true;
        }

        expectEqual(true, threwOnAdd, "Snapshot add must throw UnsupportedOperationException");
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + ": expected " + expected + ", got " + actual);
        }
    }
}
