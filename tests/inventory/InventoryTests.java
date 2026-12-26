package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_SIZE = 0;
    private static final int EMPTY_QUANTITY = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_DOSES = 2;
    private static final int NEGATIVE_QUANTITY = -1;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String ITEM_CODE = "torch";
    private static final String ITEM_NAME = "Torch";
    private static final String MISSING_CODE = "missing";
    private static final String EMPTY_TEXT = "";
    private static final String ATTACK_MESSAGE = "Attack: Sword";
    private static final String DRINK_MESSAGE = "Drink: Potion";
    private static final String EMPTY_MESSAGE = "Empty: Potion";
    private static final String ITEM_MESSAGE = "Item: Torch";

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
        failures += runTest("equal names and case-sensitive codes", InventoryTests::testDistinctCodes);
        failures += runTest("remove and reinsert", InventoryTests::testRemoveAndReinsert);
        failures += runTest("clear twice and reuse", InventoryTests::testClearAndReuse);
        failures += runTest("immutable codes", InventoryTests::testImmutableCodes);
        failures += runTest("snapshot independence", InventoryTests::testSnapshotIndependence);
        failures += runTest("invalid item data", InventoryTests::testInvalidItemData);
        failures += runTest("exact code and empty name", InventoryTests::testExactCodeAndEmptyName);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("item and weapon quantities", InventoryTests::testItemAndWeaponQuantities);
        failures += runTest("two doses and empty potion", InventoryTests::testPotionConsumption);
        failures += runTest("one use per item", InventoryTests::testUseEachItemOnce);

        if (failures > 0) {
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
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM);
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
        Item item = new Item(ITEM_CODE, ITEM_NAME, SINGLE_ITEM);
        inventory.add(item);

        expectEqual(false, inventory.add(null), "Reject null item");
        expectEqual(false, inventory.removeByCode(null), "Reject null removal");
        expectEqual(Optional.empty(), inventory.findByCode(null), "Null lookup on nonempty inventory");
        expectEqual(List.of(ITEM_CODE), inventory.listCodes(), "No changes after null arguments");
        expectEqual(Optional.of(item), inventory.findByCode(ITEM_CODE), "Preserve stored item");
    }

    private static void testDistinctCodes() {
        String upperCaseCode = "HEALING";
        Inventory inventory = new Inventory();
        Item first = new Item(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item second = new Item(upperCaseCode, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(first), "Accept lowercase code");
        expectEqual(true, inventory.add(second), "Accept same name with uppercase code");
        expectEqual(Optional.of(first), inventory.findByCode(POTION_CODE), "Find lowercase code");
        expectEqual(Optional.of(second), inventory.findByCode(upperCaseCode), "Find uppercase code");
        List<String> expectedCodes = List.of(POTION_CODE, upperCaseCode);
        expectEqual(expectedCodes.size(), inventory.getSize(), "Count both codes");
        expectEqual(expectedCodes, inventory.listCodes(), "Keep both codes in order");
        expectEqual(true, inventory.removeByCode(upperCaseCode), "Remove only the uppercase code");
        expectEqual(Optional.of(first), inventory.findByCode(POTION_CODE), "Lowercase code remains");
    }

    private static void testRemoveAndReinsert() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        inventory.add(new Item(ITEM_CODE, ITEM_NAME, SINGLE_ITEM));
        Item replacement = new Potion(POTION_CODE, POTION_NAME, TWO_DOSES);

        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Remove absent code");
        expectEqual(true, inventory.removeByCode(new String(POTION_CODE)), "Remove by matching text");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Remove twice");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Lookup after removal");
        expectEqual(List.of(WEAPON_CODE, ITEM_CODE), inventory.listCodes(), "Remaining order");
        expectEqual(true, inventory.add(replacement), "Reuse removed code");
        expectEqual(Optional.of(replacement), inventory.findByCode(POTION_CODE), "Find replacement");
        expectEqual(List.of(WEAPON_CODE, ITEM_CODE, POTION_CODE), inventory.listCodes(), "Reinsert at end");
        expectEqual(List.of(ATTACK_MESSAGE, ITEM_MESSAGE, DRINK_MESSAGE), inventory.useAll(), "New use order");
    }

    private static void testClearAndReuse() {
        Inventory inventory = new Inventory();
        Item item = new Item(ITEM_CODE, ITEM_NAME, SINGLE_ITEM);
        inventory.add(item);
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        inventory.clear();

        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(Optional.empty(), inventory.findByCode(ITEM_CODE), "Lookup after clear");
        inventory.clear();
        expectEqual(List.of(), inventory.listCodes(), "Clear twice");
        expectEqual(List.of(), inventory.useAll(), "No actions after clear");
        expectEqual(true, inventory.add(item), "Reuse inventory after clear");
    }

    private static void testImmutableCodes() {
        Inventory inventory = new Inventory();
        List<String> emptySnapshot = inventory.listCodes();
        expectFailure(UnsupportedOperationException.class, () -> emptySnapshot.add(ITEM_CODE));
        inventory.add(new Item(ITEM_CODE, ITEM_NAME, SINGLE_ITEM));
        expectEqual(List.of(), emptySnapshot, "Empty snapshot stays empty");
        List<String> snapshot = inventory.listCodes();

        expectFailure(UnsupportedOperationException.class, () -> snapshot.add(WEAPON_CODE));
        expectFailure(UnsupportedOperationException.class, () -> snapshot.remove(ITEM_CODE));
        expectFailure(UnsupportedOperationException.class, () -> snapshot.set(0, POTION_CODE));
        expectEqual(List.of(ITEM_CODE), snapshot, "Snapshot after rejected edits");
    }

    private static void testSnapshotIndependence() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();
        List<String> expected = List.of(WEAPON_CODE, POTION_CODE);

        inventory.add(new Item(ITEM_CODE, ITEM_NAME, SINGLE_ITEM));
        expectEqual(List.of(WEAPON_CODE, POTION_CODE, ITEM_CODE), inventory.listCodes(), "Order after addition");
        expectEqual(expected, snapshot, "Snapshot after addition");
        inventory.removeByCode(WEAPON_CODE);
        expectEqual(expected, snapshot, "Snapshot after removal");
        expectEqual(List.of(POTION_CODE, ITEM_CODE), inventory.listCodes(), "Current inventory changed");
        inventory.clear();
        expectEqual(expected, snapshot, "Snapshot after clear");
        expectEqual(List.of(), inventory.listCodes(), "Current inventory is empty");
    }

    private static void testInvalidItemData() {
        String blankCode = " \t\n";
        expectFailure(IllegalArgumentException.class, () -> new Item(null, ITEM_NAME, SINGLE_ITEM));
        expectFailure(IllegalArgumentException.class, () -> new Item(EMPTY_TEXT, ITEM_NAME, SINGLE_ITEM));
        expectFailure(IllegalArgumentException.class, () -> new Item(blankCode, ITEM_NAME, SINGLE_ITEM));
        expectFailure(NullPointerException.class, () -> new Item(ITEM_CODE, null, SINGLE_ITEM));
    }

    private static void testExactCodeAndEmptyName() {
        String paddedCode = " torch ";
        Item item = new Item(paddedCode, EMPTY_TEXT, SINGLE_ITEM);
        Inventory inventory = new Inventory();
        inventory.add(item);

        expectEqual(paddedCode, item.getCode(), "Preserve spaces in nonblank code");
        expectEqual(EMPTY_TEXT, item.getName(), "Accept empty name");
        expectEqual(Optional.empty(), inventory.findByCode(ITEM_CODE), "Do not trim code");
        expectEqual(Optional.of(item), inventory.findByCode(paddedCode), "Find unmodified code");
    }

    private static void testNegativeQuantity() {
        Item item = new Item(ITEM_CODE, ITEM_NAME, NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative constructor quantity");
        item.setQuantity(SINGLE_ITEM);
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Restore positive quantity");
        item.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative setter quantity");
    }

    private static void testItemAndWeaponQuantities() {
        Item item = new Item(ITEM_CODE, ITEM_NAME, SINGLE_ITEM);
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, EMPTY_QUANTITY);

        expectEqual(ITEM_MESSAGE, item.use(), "Ordinary item message");
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Ordinary item retains quantity");
        expectEqual(ATTACK_MESSAGE, weapon.use(), "Attack with zero quantity");
        expectEqual(EMPTY_QUANTITY, weapon.getQuantity(), "Weapon retains zero quantity");
    }

    private static void testPotionConsumption() {
        Item potion = new Potion(POTION_CODE, POTION_NAME, TWO_DOSES);

        expectEqual(DRINK_MESSAGE, potion.use(), "Drink first dose");
        expectEqual(SINGLE_ITEM, potion.getQuantity(), "One dose remains");
        expectEqual(DRINK_MESSAGE, potion.use(), "Drink last dose");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Last dose consumed");
        expectEqual(EMPTY_MESSAGE, potion.use(), "Use empty potion");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Empty potion remains empty");
    }

    private static void testUseEachItemOnce() {
        String secondCode = "energy";
        String secondName = "Energy";
        Item first = new Potion(POTION_CODE, POTION_NAME, TWO_DOSES);
        Item second = new Potion(secondCode, secondName, TWO_DOSES);
        Inventory inventory = new Inventory();
        inventory.add(first);
        inventory.add(second);
        List<String> expected = List.of(DRINK_MESSAGE, "Drink: Energy");

        expectEqual(expected.size(), inventory.getSize(), "Count items regardless of dose count");
        expectEqual(expected, inventory.useAll(), "Use both potions in insertion order");
        expectEqual(SINGLE_ITEM, first.getQuantity(), "First potion used exactly once");
        expectEqual(SINGLE_ITEM, second.getQuantity(), "Second potion used exactly once");
    }

    private static void expectFailure(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception)) {
                return;
            }

            throw new AssertionError("Unexpected exception instead of " + expected.getSimpleName(), exception);
        }

        throw new AssertionError("Expected exception " + expected.getSimpleName());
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
