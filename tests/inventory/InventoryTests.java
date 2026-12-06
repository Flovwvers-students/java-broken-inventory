package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_QUANTITY = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int THREE_ITEMS = 3;
    private static final int NEGATIVE_QUANTITY = -3;

    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String SHIELD_CODE = "shield";
    private static final String SHIELD_NAME = "Shield";
    private static final String MISSING_CODE = "missing";

    private static final String ATTACK_WEAPON_MESSAGE = "Attack: Sword";
    private static final String DRINK_POTION_MESSAGE = "Drink: Potion";
    private static final String EMPTY_POTION_MESSAGE = "Empty: Potion";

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
        failures += runTest("clear inventory", InventoryTests::testClearInventory);
        failures += runTest("remove and add again", InventoryTests::testRemoveAndAddAgain);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("list codes snapshot", InventoryTests::testListCodesSnapshot);

        if (failures > 0) {
            throw new AssertionError("Failed tests: " + failures);
        }
    }

    private static void testEmptyInventory() {
        Inventory inventory = new Inventory();

        expectEqual(EMPTY_QUANTITY, inventory.getSize(), "Initial size");
        expectEqual(List.of(), inventory.listCodes(), "Initial codes");
        expectEqual(List.of(), inventory.useAll(), "Messages for an empty inventory");
    }

    private static void testDuplicateCode() {
        Inventory inventory = new Inventory();
        String duplicateCode = new String(POTION_CODE);
        String otherItemName = "Other item";
        Item original = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item duplicate = new Item(duplicateCode, otherItemName, SINGLE_ITEM);

        expectEqual(true, inventory.add(original), "First insertion");
        expectEqual(false, inventory.add(duplicate), "Duplicate code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after duplicate");
        expectEqual(Optional.of(original), inventory.findByCode(POTION_CODE), "Original item is kept");
    }

    private static void testSearchByText() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        String searchCode = new String(POTION_CODE);
        inventory.add(potion);

        expectEqual(Optional.of(potion), inventory.findByCode(searchCode), "Search by equal text");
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
        List<String> expectedFirstUse = List.of(ATTACK_WEAPON_MESSAGE, DRINK_POTION_MESSAGE);
        List<String> expectedSecondUse = List.of(ATTACK_WEAPON_MESSAGE, EMPTY_POTION_MESSAGE);

        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(expectedFirstUse, inventory.useAll(), "First use");
        expectEqual(expectedSecondUse, inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);

        expectEqual(false, inventory.add(null), "Adding null to empty inventory");
        expectEqual(false, inventory.removeByCode(null), "Removing null from empty inventory");
        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Removing absent code");
        expectEqual(EMPTY_QUANTITY, inventory.getSize(), "Size after null operations");

        inventory.add(potion);
        expectEqual(false, inventory.add(null), "Adding null to non-empty inventory");
        expectEqual(false, inventory.removeByCode(null), "Removing null from non-empty inventory");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Existing item remains untouched");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();
        String firstCode = "sword-1";
        String secondCode = "sword-2";
        Item firstSword = new Weapon(firstCode, WEAPON_NAME, SINGLE_ITEM);
        Item secondSword = new Weapon(secondCode, WEAPON_NAME, SINGLE_ITEM);
        List<String> expectedCodes = List.of(firstCode, secondCode);

        expectEqual(true, inventory.add(firstSword), "First item with shared name");
        expectEqual(true, inventory.add(secondSword), "Second item with shared name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with same names");
        expectEqual(expectedCodes, inventory.listCodes(), "Codes with same names");
        expectEqual(Optional.of(firstSword), inventory.findByCode(firstCode), "Find first item");
        expectEqual(Optional.of(secondSword), inventory.findByCode(secondCode), "Find second item");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        String capitalizedCode = "Healing";
        String upperCaseCode = "HEALING";
        String smallPotionName = "Small Potion";
        String largePotionName = "Large Potion";
        Item lowerCaseItem = new Potion(POTION_CODE, smallPotionName, SINGLE_ITEM);
        Item capitalizedItem = new Potion(capitalizedCode, largePotionName, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowerCaseItem), "Add lowercase code");
        expectEqual(true, inventory.add(capitalizedItem), "Add capitalized code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with different cases");
        expectEqual(Optional.of(lowerCaseItem), inventory.findByCode(POTION_CODE), "Find lowercase code");
        expectEqual(Optional.of(capitalizedItem), inventory.findByCode(capitalizedCode), "Find capitalized code");
        expectEqual(Optional.empty(), inventory.findByCode(upperCaseCode), "Uppercase code is absent");
    }

    private static void testClearInventory() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        inventory.clear();
        expectEqual(EMPTY_QUANTITY, inventory.getSize(), "Size after clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");
        expectEqual(List.of(), inventory.useAll(), "UseAll after clear");

        inventory.clear();
        expectEqual(EMPTY_QUANTITY, inventory.getSize(), "Size after repeated clear");
    }

    private static void testRemoveAndAddAgain() {
        Inventory inventory = new Inventory();
        String firstCode = "first";
        String secondCode = "second";
        String thirdCode = "third";
        String torchName = "Torch";
        Item firstItem = new Item(firstCode, torchName, SINGLE_ITEM);
        Item secondItem = new Weapon(secondCode, WEAPON_NAME, SINGLE_ITEM);
        Item thirdItem = new Potion(thirdCode, POTION_NAME, SINGLE_ITEM);
        List<String> expectedAfterRemove = List.of(firstCode, thirdCode);
        List<String> expectedAfterAddAgain = List.of(firstCode, thirdCode, secondCode);

        inventory.add(firstItem);
        inventory.add(secondItem);
        inventory.add(thirdItem);

        expectEqual(true, inventory.removeByCode(secondCode), "Remove existing code");
        expectEqual(false, inventory.removeByCode(secondCode), "Remove already removed code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size after removal");
        expectEqual(expectedAfterRemove, inventory.listCodes(), "Order after removal");

        expectEqual(true, inventory.add(secondItem), "Add removed code again");
        expectEqual(THREE_ITEMS, inventory.getSize(), "Size after adding again");
        expectEqual(expectedAfterAddAgain, inventory.listCodes(), "Added code appears at the end");
    }

    private static void testNegativeQuantity() {
        String torchCode = "torch";
        String torchName = "Torch";
        String emptyPotionCode = "empty-potion";
        Item item = new Item(torchCode, torchName, NEGATIVE_QUANTITY);

        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative quantity in constructor becomes zero");
        expectEqual("Item: Torch", item.use(), "Base item use output");

        item.setQuantity(SINGLE_ITEM);
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Positive quantity set");
        item.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative quantity in setQuantity becomes zero");

        Item potion = new Potion(emptyPotionCode, POTION_NAME, NEGATIVE_QUANTITY);
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Negative potion quantity becomes zero");
        expectEqual(EMPTY_POTION_MESSAGE, potion.use(), "Empty potion returns Empty");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Empty potion quantity stays zero");
    }

    private static void testListCodesSnapshot() {
        Inventory inventory = new Inventory();
        List<String> expectedSnapshot = List.of(WEAPON_CODE, POTION_CODE);
        inventory.add(new Weapon(WEAPON_CODE, WEAPON_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        List<String> snapshot = inventory.listCodes();
        expectEqual(expectedSnapshot, snapshot, "Initial snapshot contents");

        expectThrows(
                UnsupportedOperationException.class,
                () -> snapshot.add(SHIELD_CODE),
                "Snapshot must reject add"
        );
        expectThrows(
                UnsupportedOperationException.class,
                snapshot::clear,
                "Snapshot must reject clear"
        );

        inventory.add(new Item(SHIELD_CODE, SHIELD_NAME, SINGLE_ITEM));
        expectEqual(expectedSnapshot, snapshot, "Snapshot unchanged after inventory add");

        inventory.removeByCode(WEAPON_CODE);
        expectEqual(expectedSnapshot, snapshot, "Snapshot unchanged after inventory remove");

        inventory.clear();
        expectEqual(expectedSnapshot, snapshot, "Snapshot unchanged after inventory clear");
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

    private static void expectThrows(
            Class<? extends RuntimeException> expectedType,
            Runnable action,
            String context
    ) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }

            String message = context + ": expected " + expectedType.getSimpleName()
                    + ", got " + exception;
            throw new AssertionError(message, exception);
        }

        String message = context + ": expected " + expectedType.getSimpleName() + ", got nothing";
        throw new AssertionError(message);
    }
}