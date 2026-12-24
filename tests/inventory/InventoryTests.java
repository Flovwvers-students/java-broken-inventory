package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int ZERO_ITEMS = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int NEGATIVE_QUANTITY = -5;
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final String POTION_CODE = "healing";
    private static final String UPPER_POTION_CODE = "HEALING";
    private static final String POTION_NAME = "Potion";
    private static final String OTHER_NAME = "Other item";
    private static final String MISSING_CODE = "missing";
    private static final String EXPECTED_ATTACK_MESSAGE = "Attack: Sword";
    private static final String EXPECTED_DRINK_MESSAGE = "Drink: Potion";
    private static final String EXPECTED_EMPTY_MESSAGE = "Empty: Potion";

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
        failures += runTest("same names and case sensitivity", InventoryTests::testSameNamesAndCaseSensitivity);
        failures += runTest("remove and readd order", InventoryTests::testRemoveAndReaddOrder);
        failures += runTest("clear inventory", InventoryTests::testClearInventory);
        failures += runTest("negative quantity and validation", InventoryTests::testNegativeQuantityAndValidation);
        failures += runTest("codes snapshot immutability", InventoryTests::testCodesSnapshotImmutability);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(ZERO_ITEMS, inventory.getSize(), "Initial size");
        expectEqual(List.of(), inventory.listCodes(), "Initial codes");
        expectEqual(List.of(), inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testDuplicateCode() {
        Inventory inventory = new Inventory();
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item duplicate = new Item(new String(POTION_CODE), OTHER_NAME, SINGLE_ITEM);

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

        List<String> firstUseExpected = List.of(EXPECTED_ATTACK_MESSAGE, EXPECTED_DRINK_MESSAGE);
        List<String> secondUseExpected = List.of(EXPECTED_ATTACK_MESSAGE, EXPECTED_EMPTY_MESSAGE);

        expectEqual(firstUseExpected, inventory.useAll(), "First use");
        expectEqual(secondUseExpected, inventory.useAll(), "Second use");
        expectEqual(ZERO_ITEMS, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();

        expectEqual(false, inventory.add(null), "Adding null item");
        expectEqual(ZERO_ITEMS, inventory.getSize(), "Size after adding null");
        expectEqual(false, inventory.removeByCode(null), "Removing null code");
        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Removing missing code");
    }

    private static void testSameNamesAndCaseSensitivity() {
        Inventory inventory = new Inventory();
        Item lowerPotion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item upperPotion = new Potion(UPPER_POTION_CODE, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowerPotion), "Adding lowercase code");
        expectEqual(true, inventory.add(upperPotion), "Adding uppercase code with same name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with case-distinct codes");
        expectEqual(Optional.of(lowerPotion), inventory.findByCode(POTION_CODE), "Find lowercase");
        expectEqual(Optional.of(upperPotion), inventory.findByCode(UPPER_POTION_CODE), "Find uppercase");
    }

    private static void testRemoveAndReaddOrder() {
        Inventory inventory = new Inventory();
        Item sword = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(sword);
        inventory.add(potion);

        expectEqual(true, inventory.removeByCode(SWORD_CODE), "Removing first item");
        expectEqual(List.of(POTION_CODE), inventory.listCodes(), "Remaining item keeps position");

        expectEqual(true, inventory.add(sword), "Re-adding removed item");
        expectEqual(List.of(POTION_CODE, SWORD_CODE), inventory.listCodes(), "Re-added item goes to end");
    }

    private static void testClearInventory() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        inventory.clear();
        expectEqual(ZERO_ITEMS, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");

        inventory.clear();
        expectEqual(ZERO_ITEMS, inventory.getSize(), "Repeated clear is safe");
    }

    private static void testNegativeQuantityAndValidation() {
        Item negativeItem = new Item(SWORD_CODE, SWORD_NAME, NEGATIVE_QUANTITY);
        expectEqual(ZERO_ITEMS, negativeItem.getQuantity(), "Negative quantity in constructor becomes zero");

        negativeItem.setQuantity(SINGLE_ITEM);
        negativeItem.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(ZERO_ITEMS, negativeItem.getQuantity(), "Negative quantity in setter becomes zero");

        boolean blankRejected = false;

        try {
            new Item("   ", SWORD_NAME, SINGLE_ITEM);
        } catch (IllegalArgumentException exception) {
            blankRejected = true;
        }

        expectEqual(true, blankRejected, "Blank code throws IllegalArgumentException");

        boolean nullNameRejected = false;

        try {
            new Item(SWORD_CODE, null, SINGLE_ITEM);
        } catch (NullPointerException exception) {
            nullNameRejected = true;
        }

        expectEqual(true, nullNameRejected, "Null name throws NullPointerException");
    }

    private static void testCodesSnapshotImmutability() {
        Inventory inventory = new Inventory();
        Item sword = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(sword);

        List<String> snapshot = inventory.listCodes();
        boolean mutationBlocked = false;

        try {
            snapshot.add(POTION_CODE);
        } catch (UnsupportedOperationException exception) {
            mutationBlocked = true;
        }

        expectEqual(true, mutationBlocked, "Snapshot list throws UnsupportedOperationException on add");

        inventory.add(potion);
        expectEqual(List.of(SWORD_CODE), snapshot, "Snapshot keeps old contents after inventory add");

        inventory.clear();
        expectEqual(List.of(SWORD_CODE), snapshot, "Snapshot keeps old contents after inventory clear");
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
