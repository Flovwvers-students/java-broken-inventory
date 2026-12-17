package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int ZERO_QUANTITY = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int NEGATIVE_QUANTITY = -1;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String OTHER_CODE = "mana";
    private static final String OTHER_NAME = "Potion";
    private static final String SPACED_CODE = " code ";
    private static final String UPPERCASE_CODE = "HEALING";

    private InventoryTests() {
    }

    public static void main(String[] arguments) {
        int failures = 0;
        failures += runTest("empty inventory", InventoryTests::testEmptyInventory);
        failures += runTest("duplicate code", InventoryTests::testDuplicateCode);
        failures += runTest("null inventory operations", InventoryTests::testNullInventoryOperations);
        failures += runTest("search by text", InventoryTests::testSearchByText);
        failures += runTest("missing code", InventoryTests::testMissingCode);
        failures += runTest("same names and case-sensitive codes", InventoryTests::testSameNamesAndCaseSensitiveCodes);
        failures += runTest("remove and reinsert order", InventoryTests::testRemoveAndReinsertOrder);
        failures += runTest("clear inventory", InventoryTests::testClearInventory);
        failures += runTest("immutable code snapshot", InventoryTests::testImmutableCodeSnapshot);
        failures += runTest("item validation", InventoryTests::testItemValidation);
        failures += runTest("use order and potion quantity", InventoryTests::testUseOrderAndPotionQuantity);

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

    private static void testNullInventoryOperations() {
        Inventory inventory = new Inventory();

        expectEqual(false, inventory.add(null), "Adding null");
        expectEqual(false, inventory.removeByCode(null), "Removing null");
        expectEqual(0, inventory.getSize(), "Size after null operations");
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

    private static void testSameNamesAndCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        Item lowercasePotion = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item otherPotion = new Item(OTHER_CODE, OTHER_NAME, SINGLE_ITEM);
        Item uppercasePotion = new Item(UPPERCASE_CODE, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowercasePotion), "Adding the first potion");
        expectEqual(true, inventory.add(otherPotion), "Adding a potion with the same name");
        expectEqual(true, inventory.add(uppercasePotion), "Adding a code with different case");
        expectEqual(List.of(POTION_CODE, OTHER_CODE, UPPERCASE_CODE), inventory.listCodes(), "Distinct codes");
    }

    private static void testRemoveAndReinsertOrder() {
        Inventory inventory = new Inventory();
        Item potion = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item otherPotion = new Item(OTHER_CODE, OTHER_NAME, SINGLE_ITEM);
        Item replacement = new Item(POTION_CODE, "Replacement", SINGLE_ITEM);
        inventory.add(potion);
        inventory.add(otherPotion);

        expectEqual(true, inventory.removeByCode(POTION_CODE), "Removing an existing code");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Removing an absent code");
        expectEqual(List.of(OTHER_CODE), inventory.listCodes(), "Codes after removal");
        expectEqual(true, inventory.add(replacement), "Reinserting a removed code");
        expectEqual(List.of(OTHER_CODE, POTION_CODE), inventory.listCodes(), "Codes after reinsertion");
        expectEqual(Optional.of(replacement), inventory.findByCode(POTION_CODE), "Replacement item is stored");
    }

    private static void testClearInventory() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        inventory.clear();
        inventory.clear();

        expectEqual(0, inventory.getSize(), "Size after clearing");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clearing");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Removing from a cleared inventory");
    }

    private static void testImmutableCodeSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> codesSnapshot = inventory.listCodes();

        expectThrows(
                UnsupportedOperationException.class,
                () -> codesSnapshot.add(OTHER_CODE),
                "Changing the code snapshot");

        inventory.add(new Item(OTHER_CODE, OTHER_NAME, SINGLE_ITEM));
        inventory.removeByCode(POTION_CODE);

        expectEqual(List.of(POTION_CODE), codesSnapshot, "Earlier snapshot after inventory changes");
        expectEqual(List.of(OTHER_CODE), inventory.listCodes(), "Current inventory codes");
    }

    private static void testItemValidation() {
        Item itemWithNegativeQuantity = new Item(POTION_CODE, POTION_NAME, NEGATIVE_QUANTITY);

        expectEqual(ZERO_QUANTITY, itemWithNegativeQuantity.getQuantity(), "Negative constructor quantity");
        itemWithNegativeQuantity.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(ZERO_QUANTITY, itemWithNegativeQuantity.getQuantity(), "Negative setter quantity");
        expectEqual(SPACED_CODE, new Item(SPACED_CODE, "", SINGLE_ITEM).getCode(), "Code is stored as supplied");
        expectEqual("", new Item(OTHER_CODE, "", SINGLE_ITEM).getName(), "Empty item name");

        expectThrows(
                IllegalArgumentException.class,
                () -> new Item(null, POTION_NAME, SINGLE_ITEM),
                "Null item code");
        expectThrows(
                IllegalArgumentException.class,
                () -> new Item(" \t", POTION_NAME, SINGLE_ITEM),
                "Blank item code");
        expectThrows(
                NullPointerException.class,
                () -> new Item(POTION_CODE, null, SINGLE_ITEM),
                "Null item name");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon("sword", "Sword", SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(List.of("Attack: Sword", "Drink: Potion"), inventory.useAll(), "First use");
        expectEqual(List.of("Attack: Sword", "Empty: Potion"), inventory.useAll(), "Second use");
        expectEqual(0, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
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

    private static void expectThrows(
            Class<? extends RuntimeException> expectedException,
            Runnable action,
            String context) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expectedException.isInstance(exception)) {
                return;
            }

            throw new AssertionError(
                    context + ": expected " + expectedException.getSimpleName() + ", got " + exception,
                    exception);
        }

        throw new AssertionError(context + ": expected " + expectedException.getSimpleName());
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + ": expected " + expected + ", got " + actual);
        }
    }
}
