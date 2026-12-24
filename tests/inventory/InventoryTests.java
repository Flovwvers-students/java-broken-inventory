package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_INVENTORY_SIZE = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int EMPTY_QUANTITY = 0;
    private static final int TWO_DOSES = 2;
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final String KEY_CODE = "key";
    private static final String KEY_NAME = "Key";
    private static final String MISSING_CODE = "missing";
    private static final String ATTACK_MESSAGE = "Attack: Sword";
    private static final String DRINK_MESSAGE = "Drink: Potion";
    private static final String EMPTY_MESSAGE = "Empty: Potion";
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
        failures += runTest("case and equal names", InventoryTests::testCaseAndEqualNames);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("clear and reuse", InventoryTests::testClearAndReuse);
        failures += runTest("quantity limits", InventoryTests::testQuantityLimits);
        failures += runTest("single use per round", InventoryTests::testSingleUsePerRound);
        failures += runTest("read-only codes", InventoryTests::testReadOnlyCodes);
        failures += runTest("independent snapshot", InventoryTests::testIndependentSnapshot);
        failures += runTest("item validation", InventoryTests::testItemValidation);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY_INVENTORY_SIZE, inventory.getSize(), "Initial size");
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

        expectEqual(Optional.empty(), inventory.findByCode(MISSING_CODE), "Search for an absent code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Search using null");
    }

    private static void testUseOrderAndPotionQuantity() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(List.of(ATTACK_MESSAGE, DRINK_MESSAGE), inventory.useAll(), "First use");
        expectEqual(List.of(ATTACK_MESSAGE, EMPTY_MESSAGE), inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullOperations() {
        Inventory inventory = new Inventory();
        Item key = new Item(KEY_CODE, KEY_NAME, SINGLE_ITEM);
        inventory.add(key);

        expectEqual(false, inventory.add(null), "Reject null item");
        expectEqual(false, inventory.removeByCode(null), "Reject null code");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Null lookup on non-empty inventory");
        expectEqual(List.of(KEY_CODE), inventory.listCodes(), "Codes after null operations");
        expectEqual(Optional.of(key), inventory.findByCode(KEY_CODE), "Value after null operations");
    }

    private static void testCaseAndEqualNames() {
        Inventory inventory = new Inventory();
        String capitalizedCode = "KEY";
        Item first = new Item(KEY_CODE, KEY_NAME, SINGLE_ITEM);
        Item second = new Item(capitalizedCode, KEY_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(first), "Lowercase code");
        expectEqual(true, inventory.add(second), "Same name, different code");
        expectEqual(Optional.of(first), inventory.findByCode(KEY_CODE), "Lowercase lookup");
        expectEqual(Optional.of(second), inventory.findByCode(capitalizedCode), "Capitalized lookup");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        inventory.add(new Item(KEY_CODE, KEY_NAME, SINGLE_ITEM));
        Item replacement = new Potion(POTION_CODE, POTION_NAME, TWO_DOSES);

        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Remove absent code");
        expectEqual(true, inventory.removeByCode(new String(POTION_CODE)), "Remove by text");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Remove twice");
        expectEqual(List.of(SWORD_CODE, KEY_CODE), inventory.listCodes(), "Remaining order");
        expectEqual(true, inventory.add(replacement), "Reuse removed code");
        expectEqual(List.of(SWORD_CODE, KEY_CODE, POTION_CODE), inventory.listCodes(), "Reinsert at end");
        expectEqual(Optional.of(replacement), inventory.findByCode(POTION_CODE), "Replacement stored");
    }

    private static void testClearAndReuse() {
        Inventory inventory = new Inventory();
        Item key = new Item(KEY_CODE, KEY_NAME, SINGLE_ITEM);
        inventory.add(key);
        inventory.clear();
        inventory.clear();

        expectEqual(EMPTY_INVENTORY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Cleared codes");
        expectEqual(Optional.empty(), inventory.findByCode(KEY_CODE), "Cleared lookup");
        expectEqual(List.of(), inventory.useAll(), "Cleared messages");
        expectEqual(true, inventory.add(key), "Add after clear");
    }

    private static void testQuantityLimits() {
        int negativeQuantity = -3;
        Item potion = new Potion(POTION_CODE, POTION_NAME, negativeQuantity);
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Negative constructor quantity");
        potion.setQuantity(TWO_DOSES);
        potion.setQuantity(negativeQuantity);
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Negative setter quantity");
        expectEqual(EMPTY_MESSAGE, potion.use(), "Using an empty potion");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Empty potion stays empty");
    }

    private static void testSingleUsePerRound() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, TWO_DOSES);
        Item key = new Item(KEY_CODE, KEY_NAME, SINGLE_ITEM);
        inventory.add(potion);
        inventory.add(key);
        List<String> expected = List.of(DRINK_MESSAGE, "Item: Key");

        expectEqual(expected, inventory.useAll(), "First round");
        expectEqual(SINGLE_ITEM, potion.getQuantity(), "One dose consumed");
        expectEqual(expected, inventory.useAll(), "Second round");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Both doses consumed");
        expectEqual(SINGLE_ITEM, key.getQuantity(), "Regular item unchanged");
    }

    private static void testReadOnlyCodes() {
        Inventory inventory = new Inventory();
        inventory.add(new Item(KEY_CODE, KEY_NAME, SINGLE_ITEM));
        List<String> codes = inventory.listCodes();
        expectException(UnsupportedOperationException.class, () -> codes.add(SWORD_CODE));
        expectException(UnsupportedOperationException.class, () -> codes.remove(KEY_CODE));
        expectException(UnsupportedOperationException.class, () -> codes.set(0, POTION_CODE));
    }

    private static void testIndependentSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();
        List<String> original = List.of(SWORD_CODE, POTION_CODE);

        inventory.add(new Item(KEY_CODE, KEY_NAME, SINGLE_ITEM));
        expectEqual(original, snapshot, "Snapshot after insertion");
        inventory.removeByCode(SWORD_CODE);
        expectEqual(original, snapshot, "Snapshot after removal");
        inventory.clear();
        expectEqual(original, snapshot, "Snapshot after clear");
        expectEqual(List.of(), inventory.listCodes(), "Current state after clear");
    }

    private static void testItemValidation() {
        String[] invalidCodes = {null, "", "  ", "\t"};

        for (String code : invalidCodes) {
            expectException(IllegalArgumentException.class, () -> new Item(code, KEY_NAME, SINGLE_ITEM));
        }

        expectException(NullPointerException.class, () -> new Item(KEY_CODE, null, SINGLE_ITEM));
        String spacedCode = " key ";
        Item item = new Item(spacedCode, "", SINGLE_ITEM);
        expectEqual(spacedCode, item.getCode(), "Preserve whitespace around code");
        expectEqual("Item: ", item.use(), "Empty name");
    }

    private static void expectException(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (!expected.isInstance(exception)) {
                throw exception;
            }

            return;
        }

        throw new AssertionError("Expected " + expected.getSimpleName());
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
