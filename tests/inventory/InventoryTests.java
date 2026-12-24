package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int EMPTY_SIZE = 0;
    private static final int SINGLE_ITEM = 1;
    private static final int TWO_ITEMS = 2;
    private static final int NEGATIVE_QUANTITY = -5;
    private static final String POTION_CODE = "healing";
    private static final String UPPERCASE_POTION_CODE = "Healing";
    private static final String POTION_NAME = "Potion";
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final String SHIELD_CODE = "shield";
    private static final String SHIELD_NAME = "Shield";
    private static final String MISSING_CODE = "missing";
    private static final String ATTACK_SWORD_MESSAGE = "Attack: Sword";
    private static final String DRINK_POTION_MESSAGE = "Drink: Potion";
    private static final String EMPTY_POTION_MESSAGE = "Empty: Potion";
    private static final String MISMATCH_MESSAGE_FORMAT = "%s: expected %s, got %s";
    private static final String NO_EXCEPTION_MESSAGE_FORMAT = "%s: expected %s but nothing was thrown";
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
        failures += runTest("same name with different codes", InventoryTests::testSameNameDifferentCodes);
        failures += runTest("case sensitive codes", InventoryTests::testCaseSensitiveCodes);
        failures += runTest("remove order and reinsert", InventoryTests::testRemoveOrderAndReinsert);
        failures += runTest("clear and repeat clear", InventoryTests::testClearAndRepeatClear);
        failures += runTest("negative quantity and item rules", InventoryTests::testNegativeQuantityAndItemRules);
        failures += runTest("code snapshot immutability", InventoryTests::testCodeSnapshotImmutability);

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
        inventory.add(weapon);
        inventory.add(potion);

        List<String> expectedFirstUse = List.of(ATTACK_SWORD_MESSAGE, DRINK_POTION_MESSAGE);
        List<String> expectedSecondUse = List.of(ATTACK_SWORD_MESSAGE, EMPTY_POTION_MESSAGE);

        expectEqual(expectedFirstUse, inventory.useAll(), "First use");
        expectEqual(expectedSecondUse, inventory.useAll(), "Second use");
        expectEqual(EMPTY_SIZE, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        inventory.add(weapon);

        expectEqual(false, inventory.add(null), "Adding null item");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after null add");
        expectEqual(false, inventory.removeByCode(null), "Removing null code");
        expectEqual(false, inventory.removeByCode(MISSING_CODE), "Removing absent code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after failed removals");
    }

    private static void testSameNameDifferentCodes() {
        Inventory inventory = new Inventory();
        String secondPotionCode = "healing-large";
        Item firstPotion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item secondPotion = new Potion(secondPotionCode, POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(firstPotion), "Add first potion");
        expectEqual(true, inventory.add(secondPotion), "Add second potion with same name");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with shared name");

        List<String> expectedCodes = List.of(POTION_CODE, secondPotionCode);

        expectEqual(expectedCodes, inventory.listCodes(), "Codes with shared name");
        expectEqual(Optional.of(firstPotion), inventory.findByCode(POTION_CODE), "Find first shared-name item");
        expectEqual(Optional.of(secondPotion), inventory.findByCode(secondPotionCode), "Find second shared-name item");
    }

    private static void testCaseSensitiveCodes() {
        Inventory inventory = new Inventory();
        String capitalizedPotionName = "Capital Potion";
        Item lowerCaseItem = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item upperCaseItem = new Potion(UPPERCASE_POTION_CODE, capitalizedPotionName, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowerCaseItem), "Add lowercase code");
        expectEqual(true, inventory.add(upperCaseItem), "Add capitalized code");
        expectEqual(TWO_ITEMS, inventory.getSize(), "Size with different letter case");
        expectEqual(Optional.of(lowerCaseItem), inventory.findByCode(POTION_CODE), "Find lowercase code");
        expectEqual(Optional.of(upperCaseItem), inventory.findByCode(UPPERCASE_POTION_CODE), "Find capitalized code");
        expectEqual(true, inventory.removeByCode(UPPERCASE_POTION_CODE), "Remove capitalized code");
        expectEqual(Optional.of(lowerCaseItem), inventory.findByCode(POTION_CODE), "Lowercase code remains");
    }

    private static void testRemoveOrderAndReinsert() {
        Inventory inventory = new Inventory();
        Item sword = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item shield = new Item(SHIELD_CODE, SHIELD_NAME, SINGLE_ITEM);
        inventory.add(sword);
        inventory.add(potion);
        inventory.add(shield);

        expectEqual(true, inventory.removeByCode(POTION_CODE), "Remove middle item");
        expectEqual(false, inventory.removeByCode(POTION_CODE), "Repeat removal returns false");
        expectEqual(Optional.empty(), inventory.findByCode(POTION_CODE), "Removed item is absent");

        List<String> codesAfterRemoval = List.of(SWORD_CODE, SHIELD_CODE);

        expectEqual(codesAfterRemoval, inventory.listCodes(), "Order preserved after removal");

        Item reinsertedPotion = new Potion(POTION_CODE, POTION_NAME, TWO_ITEMS);

        expectEqual(true, inventory.add(reinsertedPotion), "Reinsert removed code");

        List<String> codesAfterReinsert = List.of(SWORD_CODE, SHIELD_CODE, POTION_CODE);

        expectEqual(codesAfterReinsert, inventory.listCodes(), "Reinserted code moves to end");
    }

    private static void testClearAndRepeatClear() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        inventory.clear();
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after clear");
        expectEqual(EMPTY_LIST, inventory.listCodes(), "Codes after clear");
        expectEqual(EMPTY_LIST, inventory.useAll(), "Messages after clear");

        inventory.clear();
        expectEqual(EMPTY_SIZE, inventory.getSize(), "Size after second clear");
    }

    private static void testNegativeQuantityAndItemRules() {
        String spacedCode = "  torch  ";
        String torchName = "Torch";
        String emptyName = "";
        String blankCode = "   ";
        String expectedTorchUse = "Item: Torch";
        String expectedUnnamedUse = "Item: ";
        Item torch = new Item(spacedCode, torchName, NEGATIVE_QUANTITY);

        expectEqual(EMPTY_SIZE, torch.getQuantity(), "Negative constructor quantity clamps to zero");
        expectEqual(spacedCode, torch.getCode(), "Non-blank code keeps surrounding spaces");
        expectEqual(expectedTorchUse, torch.use(), "Base item use text");

        torch.setQuantity(TWO_ITEMS);
        expectEqual(TWO_ITEMS, torch.getQuantity(), "Positive setQuantity updates value");
        torch.setQuantity(NEGATIVE_QUANTITY);
        expectEqual(EMPTY_SIZE, torch.getQuantity(), "Negative setQuantity clamps to zero");

        Potion emptyPotion = new Potion(POTION_CODE, POTION_NAME, NEGATIVE_QUANTITY);

        expectEqual(EMPTY_SIZE, emptyPotion.getQuantity(), "Potion negative quantity clamps to zero");
        expectEqual(EMPTY_POTION_MESSAGE, emptyPotion.use(), "Zero potion returns Empty");
        expectEqual(EMPTY_SIZE, emptyPotion.getQuantity(), "Zero potion stays at zero");

        Item unnamedItem = new Item(SHIELD_CODE, emptyName, SINGLE_ITEM);

        expectEqual(expectedUnnamedUse, unnamedItem.use(), "Empty item name is allowed");

        expectThrows(
                IllegalArgumentException.class,
                () -> new Item(null, torchName, SINGLE_ITEM),
                "Null item code");
        expectThrows(
                IllegalArgumentException.class,
                () -> new Item(emptyName, torchName, SINGLE_ITEM),
                "Empty item code");
        expectThrows(
                IllegalArgumentException.class,
                () -> new Item(blankCode, torchName, SINGLE_ITEM),
                "Blank item code");
        expectThrows(
                NullPointerException.class,
                () -> new Item(SHIELD_CODE, null, SINGLE_ITEM),
                "Null item name");
    }

    private static void testCodeSnapshotImmutability() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));

        List<String> snapshot = inventory.listCodes();
        List<String> expectedSnapshot = List.of(SWORD_CODE, POTION_CODE);

        expectThrows(
                UnsupportedOperationException.class,
                () -> snapshot.add(SHIELD_CODE),
                "Adding to snapshot must fail");
        expectThrows(
                UnsupportedOperationException.class,
                () -> snapshot.remove(EMPTY_SIZE),
                "Removing from snapshot must fail");
        expectThrows(
                UnsupportedOperationException.class,
                snapshot::clear,
                "Clearing snapshot must fail");

        inventory.add(new Item(SHIELD_CODE, SHIELD_NAME, SINGLE_ITEM));
        expectEqual(expectedSnapshot, snapshot, "Snapshot unchanged after inventory add");

        inventory.removeByCode(SWORD_CODE);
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
            throw new AssertionError(String.format(MISMATCH_MESSAGE_FORMAT, context, expected, actual));
        }
    }

    private static void expectThrows(
            Class<? extends RuntimeException> expectedType,
            Runnable action,
            String context) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }

            String actualName = exception.getClass().getSimpleName();
            throw new AssertionError(
                    String.format(MISMATCH_MESSAGE_FORMAT, context, expectedType.getSimpleName(), actualName));
        }

        throw new AssertionError(
                String.format(NO_EXCEPTION_MESSAGE_FORMAT, context, expectedType.getSimpleName()));
    }
}
