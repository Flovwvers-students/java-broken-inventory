package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int NO_FAILURES = 0;
    private static final int ONE_FAILURE = 1;
    private static final int EMPTY_SIZE = 0;
    private static final int EMPTY_QUANTITY = 0;
    private static final int SINGLE_ITEM = 1;
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String ATTACK_MESSAGE = "Attack: Sword";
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
        failures += runTest("null item and code", InventoryTests::testNullItemAndCode);
        failures += runTest("case-sensitive codes and equal names", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("clear twice", InventoryTests::testClear);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("unmodifiable codes", InventoryTests::testUnmodifiableCodes);
        failures += runTest("independent snapshot", InventoryTests::testIndependentSnapshot);

        if (failures > NO_FAILURES) {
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
        String duplicateName = "Other item";
        Item duplicate = new Item(new String(POTION_CODE), duplicateName, SINGLE_ITEM);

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
        inventory.add(weapon);
        inventory.add(potion);

        List<String> firstMessages = List.of(ATTACK_MESSAGE, "Drink: Potion");
        List<String> secondMessages = List.of(ATTACK_MESSAGE, "Empty: Potion");
        expectEqual(firstMessages, inventory.useAll(), "First use");
        expectEqual(secondMessages, inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullItemAndCode() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);

        expectEqual(false, inventory.add(null), "Reject null item");
        expectEqual(false, inventory.removeByCode(null), "Reject null code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after null arguments");
        expectEqual(Optional.of(potion), inventory.findByCode(POTION_CODE), "Keep existing item");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        String capitalizedCode = "Healing";
        Item first = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item second = new Potion(capitalizedCode, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(first), "Add lowercase code");
        expectEqual(true, inventory.add(second), "Add same name with different code");
        expectEqual(Optional.of(first), inventory.findByCode(POTION_CODE), "Find lowercase code");
        expectEqual(Optional.of(second), inventory.findByCode(capitalizedCode), "Find capitalized code");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = new Inventory();
        String keyCode = "key";
        String keyName = "Key";
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        inventory.add(potion);
        inventory.add(new Item(keyCode, keyName, SINGLE_ITEM));
        List<String> remainingCodes = List.of(WEAPON_CODE, keyCode);
        List<String> reorderedCodes = List.of(WEAPON_CODE, keyCode, POTION_CODE);

        expectEqual(true, inventory.removeByCode(new String(POTION_CODE)), "Remove by equal text");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Remove absent code");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Search after removal");
        expectEqual(remainingCodes, inventory.listCodes(), "Order after removal");
        expectEqual(true, inventory.add(potion), "Reuse removed code");
        expectEqual(reorderedCodes, inventory.listCodes(), "Reinserted code goes last");
    }

    private static void testClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        inventory.clear();
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Search after clear");

        inventory.clear();
        expectEqual(List.of(), inventory.listCodes(), "Codes after repeated clear");
        expectEqual(List.of(), inventory.useAll(), "Messages after repeated clear");
    }

    private static void testNegativeQuantity() {
        int negativeQuantity = -3;
        Item item = new Item(POTION_CODE, POTION_NAME, negativeQuantity);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative initial quantity");

        item.setQuantity(SINGLE_ITEM);
        item.setQuantity(negativeQuantity);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative quantity in setter");
    }

    private static void testUnmodifiableCodes() {
        Inventory inventory = new Inventory();
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> codes = inventory.listCodes();

        try {
            codes.add(WEAPON_CODE);
            throw new AssertionError("The snapshot accepted a new code");
        } catch (UnsupportedOperationException exception) {
            expectEqual(SINGLE_ITEM, codes.size(), "Size after rejected addition");
        }
    }

    private static void testIndependentSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();
        List<String> expectedCodes = List.of(WEAPON_CODE);

        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        expectEqual(expectedCodes, snapshot, "Snapshot after addition");
        inventory.removeByCode(WEAPON_CODE);
        expectEqual(expectedCodes, snapshot, "Snapshot after removal");
        inventory.clear();
        expectEqual(expectedCodes, snapshot, "Snapshot after clear");
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return NO_FAILURES;
        } catch (AssertionError | RuntimeException exception) {
            System.err.println("FAIL " + name + ": " + exception);
            return ONE_FAILURE;
        }
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + ": expected " + expected + ", got " + actual);
        }
    }
}
