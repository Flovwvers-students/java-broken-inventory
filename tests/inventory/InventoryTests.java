package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int ZERO_COUNT = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int DOUBLE_DOSE = 2;
    private static final int NEGATIVE_AMOUNT = -3;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final String AXE_CODE = "axe";
    private static final String AXE_NAME = "Axe";
    private static final String MANA_CODE = "mana";
    private static final String UPPER_MANA_CODE = "MANA";
    private static final String MANA_NAME = "Elixir";
    private static final String ABSENT_CODE = "missing";
    private static final String ATTACK_SWORD_TEXT = "Attack: Sword";
    private static final String DRINK_POTION_TEXT = "Drink: Potion";
    private static final String EMPTY_POTION_TEXT = "Empty: Potion";
    private static final String MISMATCH_FORMAT = "%s: expected %s, got %s";
    private static final String MISSING_EXCEPTION_FORMAT = "%s: expected %s was not thrown";
    private static final List<String> EMPTY_CODES = List.of();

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
        failures += runTest("shared names and case sensitivity", InventoryTests::testSharedNamesAndCaseSensitivity);
        failures += runTest("removal reinsertion and clear", InventoryTests::testRemovalReinsertionAndClear);
        failures += runTest("negative quantity and multi dose", InventoryTests::testNegativeQuantityAndMultiDose);
        failures += runTest("item constructor validation", InventoryTests::testItemConstructorValidation);
        failures += runTest("listCodes snapshot behavior", InventoryTests::testListCodesSnapshot);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(ZERO_COUNT, inventory.getSize(), "Initial size");
        expectEqual(EMPTY_CODES, inventory.listCodes(), "Initial codes");
        expectEqual(EMPTY_CODES, inventory.useAll(), "Messages for an empty inventory");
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

        expectEqual(Optional.empty(), inventory.findByCode(ABSENT_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        List<String> firstExpectedMessages = List.of(ATTACK_SWORD_TEXT, DRINK_POTION_TEXT);
        List<String> secondExpectedMessages = List.of(ATTACK_SWORD_TEXT, EMPTY_POTION_TEXT);

        expectEqual(firstExpectedMessages, inventory.useAll(), "First use");
        expectEqual(secondExpectedMessages, inventory.useAll(), "Second use");
        expectEqual(ZERO_COUNT, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullArguments() {
        Inventory inventory = new Inventory();
        Item axe = new Weapon(AXE_CODE, AXE_NAME, SINGLE_ITEM);
        inventory.add(axe);

        expectEqual(false, inventory.add(null), "Null item is rejected");
        expectEqual(false, inventory.removeByCode(null), "Null code removal returns false");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Null code lookup is empty");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size unchanged after null calls");
    }

    private static void testSharedNamesAndCaseSensitivity() {
        Inventory inventory = new Inventory();
        String smallElixirCode = "mana-small";
        Item firstElixir = new Potion(MANA_CODE, MANA_NAME, SINGLE_ITEM);
        Item secondElixir = new Potion(smallElixirCode, MANA_NAME, SINGLE_ITEM);
        Item upperCaseElixir = new Potion(UPPER_MANA_CODE, MANA_NAME, SINGLE_ITEM);
        int expectedThreeItems = 3;

        expectEqual(true, inventory.add(firstElixir), "Insert lowercase mana");
        expectEqual(true, inventory.add(secondElixir), "Insert second item with same name");
        expectEqual(true, inventory.add(upperCaseElixir), "Insert uppercase MANA");
        expectEqual(expectedThreeItems, inventory.getSize(), "All three distinct codes stored");

        List<String> expectedOrder = List.of(MANA_CODE, smallElixirCode, UPPER_MANA_CODE);

        expectEqual(expectedOrder, inventory.listCodes(), "Insertion order for shared names and case");
        expectEqual(Optional.of(firstElixir), inventory.findByCode(MANA_CODE), "Find lowercase key");
        expectEqual(Optional.of(upperCaseElixir), inventory.findByCode(UPPER_MANA_CODE), "Find uppercase key");
    }

    private static void testRemovalReinsertionAndClear() {
        Inventory inventory = new Inventory();
        Item axe = new Weapon(AXE_CODE, AXE_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item sword = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        inventory.add(axe);
        inventory.add(potion);
        inventory.add(sword);

        int expectedSizeAfterRemoval = 2;

        expectEqual(false, inventory.removeByCode(ABSENT_CODE), "Remove missing code");
        expectEqual(true, inventory.removeByCode(POTION_CODE), "Remove middle entry");
        expectEqual(expectedSizeAfterRemoval, inventory.getSize(), "Size after removing one item");

        List<String> remainingCodes = List.of(AXE_CODE, SWORD_CODE);

        expectEqual(remainingCodes, inventory.listCodes(), "Remaining order preserved");

        Item newPotion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(newPotion), "Re-add removed code");

        List<String> reorderedCodes = List.of(AXE_CODE, SWORD_CODE, POTION_CODE);

        expectEqual(reorderedCodes, inventory.listCodes(), "Re-added code appended to end");

        inventory.clear();
        expectEqual(ZERO_COUNT, inventory.getSize(), "Size after clear");
        expectEqual(EMPTY_CODES, inventory.listCodes(), "Codes empty after clear");

        inventory.clear();
        expectEqual(ZERO_COUNT, inventory.getSize(), "Repeated clear stays empty");
    }

    private static void testNegativeQuantityAndMultiDose() {
        String lanternCode = "lantern";
        String lanternName = "Lantern";
        String expectedLanternText = "Item: Lantern";
        Item lantern = new Item(lanternCode, lanternName, NEGATIVE_AMOUNT);

        expectEqual(ZERO_COUNT, lantern.getQuantity(), "Negative constructor value becomes zero");
        expectEqual(expectedLanternText, lantern.use(), "Item use output");
        expectEqual(ZERO_COUNT, lantern.getQuantity(), "Item use keeps quantity");

        lantern.setQuantity(DOUBLE_DOSE);
        expectEqual(DOUBLE_DOSE, lantern.getQuantity(), "Set positive quantity");
        lantern.setQuantity(NEGATIVE_AMOUNT);
        expectEqual(ZERO_COUNT, lantern.getQuantity(), "Negative setQuantity becomes zero");

        Potion doublePotion = new Potion(POTION_CODE, POTION_NAME, DOUBLE_DOSE);

        expectEqual(DRINK_POTION_TEXT, doublePotion.use(), "First sip from two-dose potion");
        expectEqual(SINGLE_ITEM, doublePotion.getQuantity(), "One dose left");
        expectEqual(DRINK_POTION_TEXT, doublePotion.use(), "Second sip from two-dose potion");
        expectEqual(ZERO_COUNT, doublePotion.getQuantity(), "Zero doses left");
        expectEqual(EMPTY_POTION_TEXT, doublePotion.use(), "Third sip on empty potion");
        expectEqual(ZERO_COUNT, doublePotion.getQuantity(), "Quantity remains zero");
    }

    private static void testItemConstructorValidation() {
        String rawCode = " key-1 ";
        String emptyText = "";
        String whitespaceCode = " \t ";
        String expectedEmptyItemText = "Item: ";
        Item blankNamedItem = new Item(rawCode, emptyText, SINGLE_ITEM);

        expectEqual(rawCode, blankNamedItem.getCode(), "Code with surrounding spaces is kept as passed");
        expectEqual(expectedEmptyItemText, blankNamedItem.use(), "Empty name is permitted");

        verifyThrows(
                IllegalArgumentException.class,
                () -> new Item(null, AXE_NAME, SINGLE_ITEM),
                "Null code throws IllegalArgumentException");
        verifyThrows(
                IllegalArgumentException.class,
                () -> new Item(emptyText, AXE_NAME, SINGLE_ITEM),
                "Empty code throws IllegalArgumentException");
        verifyThrows(
                IllegalArgumentException.class,
                () -> new Item(whitespaceCode, AXE_NAME, SINGLE_ITEM),
                "Whitespace code throws IllegalArgumentException");
        verifyThrows(
                NullPointerException.class,
                () -> new Item(AXE_CODE, null, SINGLE_ITEM),
                "Null name throws NullPointerException");
    }

    private static void testListCodesSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(AXE_CODE, AXE_NAME, SINGLE_ITEM));
        inventory.add(new Potion(MANA_CODE, MANA_NAME, SINGLE_ITEM));

        List<String> snapshot = inventory.listCodes();
        List<String> originalCodes = List.of(AXE_CODE, MANA_CODE);
        boolean addBlocked = false;

        try {
            snapshot.add(SWORD_CODE);
        } catch (UnsupportedOperationException exception) {
            addBlocked = true;
        }

        expectEqual(true, addBlocked, "Snapshot rejects add");

        boolean removeBlocked = false;

        try {
            snapshot.remove(AXE_CODE);
        } catch (UnsupportedOperationException exception) {
            removeBlocked = true;
        }

        expectEqual(true, removeBlocked, "Snapshot rejects remove");

        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.removeByCode(AXE_CODE);
        expectEqual(originalCodes, snapshot, "Snapshot unaffected by add and remove");

        inventory.clear();
        expectEqual(originalCodes, snapshot, "Snapshot unaffected by clear");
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
            throw new AssertionError(String.format(MISMATCH_FORMAT, context, expected, actual));
        }
    }

    private static void verifyThrows(
            Class<? extends RuntimeException> expectedException,
            Runnable call,
            String context) {
        try {
            call.run();
        } catch (RuntimeException exception) {
            if (!expectedException.isInstance(exception)) {
                String actualType = exception.getClass().getSimpleName();
                throw new AssertionError(
                        String.format(MISMATCH_FORMAT, context, expectedException.getSimpleName(), actualType));
            }

            return;
        }

        throw new AssertionError(
                String.format(MISSING_EXCEPTION_FORMAT, context, expectedException.getSimpleName()));
    }
}
