package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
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
        failures += runTest("null operations", InventoryTests::testNullOperations);
        failures += runTest("same name and case-sensitive codes", InventoryTests::testNamesAndCase);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("clear", InventoryTests::testClear);
        failures += runTest("code snapshots", InventoryTests::testCodeSnapshots);
        failures += runTest("item validation and base use", InventoryTests::testItemValidation);
        failures += runTest("single use per item", InventoryTests::testSingleUsePerItem);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }

        System.out.println("All inventory tests passed.");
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
        Item weapon = new Weapon("sword", "Sword", SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(List.of("Attack: Sword", "Drink: Potion"), inventory.useAll(), "First use");
        expectEqual(List.of("Attack: Sword", "Empty: Potion"), inventory.useAll(), "Second use");
        expectEqual(0, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullOperations() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);

        expectEqual(false, inventory.add(null), "Null insertion");
        expectEqual(false, inventory.removeByCode(null), "Null removal");
        expectEqual(List.of(POTION_CODE), inventory.listCodes(), "Codes after null operations");
        expectEqual(Optional.of(potion), inventory.findByCode(POTION_CODE), "Item after null operations");
    }

    private static void testNamesAndCase() {
        Inventory inventory = new Inventory();
        String capitalizedCode = "Healing";
        Item lowerCase = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item capitalized = new Item(capitalizedCode, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowerCase), "Insert lower-case code");
        expectEqual(true, inventory.add(capitalized), "Insert different code with the same name");
        expectEqual(List.of(POTION_CODE, capitalizedCode), inventory.listCodes(), "Case-sensitive order");
        expectEqual(Optional.of(capitalized), inventory.findByCode(capitalizedCode), "Exact-case lookup");
        expectEqual(Optional.empty(), inventory.findByCode("HEALING"), "Wrong-case lookup");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = new Inventory();
        String weaponCode = "dagger";
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item weapon = new Weapon(weaponCode, "Dagger", SINGLE_ITEM);
        inventory.add(potion);
        inventory.add(weapon);

        expectEqual(true, inventory.removeByCode(new String(POTION_CODE)), "Remove by equal text");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Remove absent code");
        expectEqual(List.of(weaponCode), inventory.listCodes(), "Remaining code");
        expectEqual(true, inventory.add(potion), "Reinsert removed code");
        expectEqual(List.of(weaponCode, POTION_CODE), inventory.listCodes(), "Reinserted code appears last");
    }

    private static void testClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        inventory.clear();
        inventory.clear();

        expectEqual(0, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");
        expectEqual(List.of(), inventory.useAll(), "Messages after clear");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Search after clear");
    }

    private static void testCodeSnapshots() {
        Inventory inventory = new Inventory();
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> originalCodes = inventory.listCodes();
        String weaponCode = "axe";
        Item weapon = new Weapon(weaponCode, "Axe", SINGLE_ITEM);

        expectThrows(UnsupportedOperationException.class, () -> originalCodes.add(weaponCode), "Snapshot mutation");
        inventory.add(weapon);
        expectEqual(List.of(POTION_CODE), originalCodes, "Snapshot after add");
        inventory.removeByCode(POTION_CODE);
        expectEqual(List.of(POTION_CODE), originalCodes, "Snapshot after remove");
        inventory.clear();
        expectEqual(List.of(POTION_CODE), originalCodes, "Snapshot after clear");
    }

    private static void testItemValidation() {
        int negativeQuantity = -3;
        String validCode = "  book  ";
        String validName = "Book";

        expectThrows(IllegalArgumentException.class, () -> new Item(null, validName, 0), "Null code");
        expectThrows(IllegalArgumentException.class, () -> new Item("", validName, 0), "Empty code");
        expectThrows(IllegalArgumentException.class, () -> new Item(" \t", validName, 0), "Blank code");
        expectThrows(NullPointerException.class, () -> new Item(validCode, null, 0), "Null name");

        Item item = new Item(validCode, "", negativeQuantity);
        expectEqual(validCode, item.getCode(), "Code is preserved");
        expectEqual("", item.getName(), "Empty name is valid");
        expectEqual(0, item.getQuantity(), "Negative constructor quantity is clamped");
        item.setQuantity(SINGLE_ITEM);
        expectEqual("Item: ", item.use(), "Base item use");
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Base item quantity after use");
        item.setQuantity(negativeQuantity);
        expectEqual(0, item.getQuantity(), "Negative setter quantity is clamped");
    }

    private static void testSingleUsePerItem() {
        Inventory inventory = new Inventory();
        int initialQuantity = 2;
        Potion first = new Potion(POTION_CODE, POTION_NAME, initialQuantity);
        Potion second = new Potion("mana", "Mana", initialQuantity);
        inventory.add(first);
        inventory.add(second);

        expectEqual(List.of("Drink: Potion", "Drink: Mana"), inventory.useAll(), "Potion order");
        expectEqual(SINGLE_ITEM, first.getQuantity(), "First potion used once");
        expectEqual(SINGLE_ITEM, second.getQuantity(), "Second potion used once");
    }

    private static void expectThrows(Class<? extends RuntimeException> expected, Runnable action, String context) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception)) {
                return;
            }

            throw new AssertionError(context + ": expected " + expected.getSimpleName(), exception);
        }

        throw new AssertionError(context + ": expected " + expected.getSimpleName());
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
}
