package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_SIZE = 0;
    private static final int EMPTY_QUANTITY = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int THREE_ITEMS = 3;
    private static final int TEST_PASSED = 0;
    private static final int TEST_FAILED = 1;
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String SHIELD_CODE = "shield";
    private static final String SHIELD_NAME = "Shield";
    private static final String MISSING_CODE = "missing";
    private static final String ATTACK_SWORD_MESSAGE = "Attack: Sword";
    private static final String DRINK_POTION_MESSAGE = "Drink: Potion";
    private static final String EMPTY_POTION_MESSAGE = "Empty: Potion";
    private static final List<String> EMPTY_LIST = List.of();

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
        failures += runTest("case sensitive codes", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("remove order and readd", InventoryTests::testRemoveOrderAndReadd);
        failures += runTest("clear and repeated clear", InventoryTests::testClearAndRepeatedClear);
        failures += runTest(
                "negative quantity and item validation",
                InventoryTests::testNegativeQuantityAndItemValidation);
        failures += runTest("list codes snapshot", InventoryTests::testListCodesSnapshot);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Initial size");
        expectEqual(EMPTY_LIST, inventory.listCodes(), "Initial codes");
        expectEqual(EMPTY_LIST, inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testDuplicateCode() {
        Inventory inventory = new Inventory();
        String duplicateName = "Other item";
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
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

        expectEqual(Optional.empty(), inventory.findByCode(MISSING_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        List<String> expectedFirstUse = List.of(ATTACK_SWORD_MESSAGE, DRINK_POTION_MESSAGE);
        List<String> expectedSecondUse = List.of(ATTACK_SWORD_MESSAGE, EMPTY_POTION_MESSAGE);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(expectedFirstUse, inventory.useAll(), "First use");
        expectEqual(expectedSecondUse, inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);

        expectEqual(false, inventory.add(null), "Adding null to empty inventory");
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after adding null");
        expectEqual(false, inventory.removeByCode(null), "Removing null from empty inventory");

        inventory.add(weapon);

        expectEqual(false, inventory.add(null), "Adding null to non-empty inventory");
        expectEqual(false, inventory.removeByCode(null), "Removing null from non-empty inventory");
        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Removing absent code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size unchanged after invalid operations");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();
        String smallPotionCode = "potion-small";
        String largePotionCode = "potion-large";
        Item smallPotion = new Potion(smallPotionCode, POTION_NAME, SINGLE_ITEM);
        Item largePotion = new Potion(largePotionCode, POTION_NAME, SINGLE_ITEM);
        List<String> expectedCodes = List.of(smallPotionCode, largePotionCode);

        expectEqual(true, inventory.add(smallPotion), "First item with shared name");
        expectEqual(true, inventory.add(largePotion), "Second item with shared name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with same names and different codes");
        expectEqual(expectedCodes, inventory.listCodes(), "Order of codes with shared name");
        expectEqual(Optional.of(smallPotion), inventory.findByCode(smallPotionCode), "Find first shared-name item");
        expectEqual(Optional.of(largePotion), inventory.findByCode(largePotionCode), "Find second shared-name item");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        String capitalizedCode = "Healing";
        String uppercaseCode = "HEALING";
        String capitalizedName = "Strong Potion";
        Item lowercasePotion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item capitalizedPotion = new Potion(capitalizedCode, capitalizedName, SINGLE_ITEM);
        List<String> expectedCodes = List.of(POTION_CODE, capitalizedCode);

        expectEqual(true, inventory.add(lowercasePotion), "Add lowercase code");
        expectEqual(true, inventory.add(capitalizedPotion), "Add capitalized code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with case-different codes");
        expectEqual(expectedCodes, inventory.listCodes(), "Codes preserve case and order");
        expectEqual(Optional.of(lowercasePotion), inventory.findByCode(POTION_CODE), "Find lowercase code");
        expectEqual(Optional.of(capitalizedPotion), inventory.findByCode(capitalizedCode), "Find capitalized code");
        expectEqual(Optional.empty(), inventory.findByCode(uppercaseCode), "Absent uppercase code");
    }

    private static void testRemoveOrderAndReadd() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item shield = new Item(SHIELD_CODE, SHIELD_NAME, SINGLE_ITEM);
        String refreshedPotionName = "Refreshed Potion";
        Item refreshedPotion = new Potion(POTION_CODE, refreshedPotionName, SINGLE_ITEM);
        List<String> expectedAfterRemove = List.of(SWORD_CODE, SHIELD_CODE);
        List<String> expectedAfterReadd = List.of(SWORD_CODE, SHIELD_CODE, POTION_CODE);

        inventory.add(weapon);
        inventory.add(potion);
        inventory.add(shield);

        expectEqual(true, inventory.removeByCode(POTION_CODE), "Remove middle item");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Second remove of same code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size after removal");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Removed item not found");
        expectEqual(expectedAfterRemove, inventory.listCodes(), "Remaining order preserved");

        expectEqual(true, inventory.add(refreshedPotion), "Re-add removed code");
        expectEqual(THREE_ITEMS, inventory.getSize(), "Size after re-adding");
        expectEqual(expectedAfterReadd, inventory.listCodes(), "Re-added code appears at end");
        expectEqual(Optional.of(refreshedPotion), inventory.findByCode(POTION_CODE), "Re-added item returned");
    }

    private static void testClearAndRepeatedClear() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        List<String> expectedAfterReadd = List.of(SHIELD_CODE);
        Item shield = new Item(SHIELD_CODE, SHIELD_NAME, SINGLE_ITEM);

        inventory.add(weapon);
        inventory.add(potion);
        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(EMPTY_LIST, inventory.listCodes(), "Codes after clear");
        expectEqual(EMPTY_LIST, inventory.useAll(), "Messages after clear");
        expectEqual(Optional.empty(), inventory.findByCode(SWORD_CODE), "Find after clear");

        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after repeated clear");
        expectEqual(EMPTY_LIST, inventory.listCodes(), "Codes after repeated clear");
        expectEqual(true, inventory.add(shield), "Add item after clear");
        expectEqual(expectedAfterReadd, inventory.listCodes(), "Codes after adding post-clear");
    }

    private static void testNegativeQuantityAndItemValidation() {
        int negativeConstructorQuantity = -5;
        int negativeUpdatedQuantity = -3;
        int positiveQuantity = 2;
        String blankCode = "   ";
        String emptyText = "";
        String paddedCode = "  key  ";
        String keyName = "Key";
        String expectedEmptyNameUse = "Item: ";

        Item clampedItem = new Item(SHIELD_CODE, SHIELD_NAME, negativeConstructorQuantity);
        expectEqual(EMPTY_QUANTITY, clampedItem.getQuantity(), "Negative quantity clamped in constructor");

        clampedItem.setQuantity(positiveQuantity);
        expectEqual(positiveQuantity, clampedItem.getQuantity(), "Positive quantity updated");

        clampedItem.setQuantity(negativeUpdatedQuantity);
        expectEqual(EMPTY_QUANTITY, clampedItem.getQuantity(), "Negative quantity clamped in setter");

        Item emptyPotion = new Potion(POTION_CODE, POTION_NAME, negativeConstructorQuantity);
        expectEqual(EMPTY_QUANTITY, emptyPotion.getQuantity(), "Negative potion quantity clamped to zero");
        expectEqual(EMPTY_POTION_MESSAGE, emptyPotion.use(), "Negative potion reports empty");
        expectEqual(EMPTY_QUANTITY, emptyPotion.getQuantity(), "Empty potion quantity remains zero");

        Item emptyNameItem = new Item(paddedCode, emptyText, SINGLE_ITEM);
        expectEqual(paddedCode, emptyNameItem.getCode(), "Non-blank code stored as passed");
        expectEqual(emptyText, emptyNameItem.getName(), "Empty name allowed");
        expectEqual(expectedEmptyNameUse, emptyNameItem.use(), "Item with empty name use message");

        expectIllegalArgument(() -> new Item(null, keyName, SINGLE_ITEM), "Null code rejected");
        expectIllegalArgument(() -> new Item(emptyText, keyName, SINGLE_ITEM), "Empty code rejected");
        expectIllegalArgument(() -> new Item(blankCode, keyName, SINGLE_ITEM), "Blank code rejected");
        expectNullPointer(() -> new Item(SWORD_CODE, null, SINGLE_ITEM), "Null name rejected");
    }

    private static void testListCodesSnapshot() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item shield = new Item(SHIELD_CODE, SHIELD_NAME, SINGLE_ITEM);
        List<String> expectedSnapshot = List.of(SWORD_CODE, POTION_CODE);
        List<String> expectedExpandedCodes = List.of(SWORD_CODE, POTION_CODE, SHIELD_CODE);
        String extraCode = "extra";

        inventory.add(weapon);
        inventory.add(potion);

        List<String> snapshot = inventory.listCodes();
        expectEqual(expectedSnapshot, snapshot, "Initial snapshot contents");

        expectUnsupportedOperation(() -> snapshot.add(extraCode), "Adding to code snapshot throws");
        expectUnsupportedOperation(() -> snapshot.remove(0), "Removing from code snapshot throws");
        expectUnsupportedOperation(snapshot::clear, "Clearing code snapshot throws");

        inventory.add(shield);
        expectEqual(expectedSnapshot, snapshot, "Snapshot unchanged after inventory add");
        expectEqual(expectedExpandedCodes, inventory.listCodes(), "New list reflects inventory add");

        inventory.removeByCode(SWORD_CODE);
        expectEqual(expectedSnapshot, snapshot, "Snapshot unchanged after inventory remove");

        inventory.clear();
        expectEqual(expectedSnapshot, snapshot, "Snapshot unchanged after inventory clear");
        expectEqual(EMPTY_LIST, inventory.listCodes(), "New list empty after inventory clear");
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return TEST_PASSED;
        } catch (AssertionError | RuntimeException exception) {
            System.err.println("FAIL " + name + ": " + exception);
            return TEST_FAILED;
        }
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + ": expected " + expected + ", got " + actual);
        }
    }

    private static void expectUnsupportedOperation(Runnable action, String context) {
        try {
            action.run();
        } catch (UnsupportedOperationException exception) {
            return;
        }

        throw new AssertionError(context + ": expected UnsupportedOperationException");
    }

    private static void expectIllegalArgument(Runnable action, String context) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            return;
        }

        throw new AssertionError(context + ": expected IllegalArgumentException");
    }

    private static void expectNullPointer(Runnable action, String context) {
        try {
            action.run();
        } catch (NullPointerException exception) {
            return;
        }

        throw new AssertionError(context + ": expected NullPointerException");
    }
}
