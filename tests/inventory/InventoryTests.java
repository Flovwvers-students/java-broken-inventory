package inventory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InventoryTests {
    private static final int SINGLE_ITEM = 1;
    private static final int EMPTY_QUANTITY = 0;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";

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
        failures += runTest("same name and case sensitivity", InventoryTests::testSameNameAndCaseSensitivity);
        failures += runTest("remove, re-add and clear", InventoryTests::testRemoveReaddAndClear);
        failures += runTest("negative quantity", InventoryTests::testNegativeQuantity);
        failures += runTest("immutable code snapshot", InventoryTests::testImmutableCodeSnapshot);
        failures += runTest("invalid item codes", InventoryTests::testInvalidItemCodes);
        failures += runTest("null item name", InventoryTests::testNullItemName);
        failures += runTest("base item and weapon messages", InventoryTests::testItemAndWeaponMessages);

        System.out.println("Tests passed: " + (13 - failures) + "/13");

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
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(weapon);
        inventory.add(potion);

        expectEqual(List.of("Attack: Sword", "Drink: Potion"), inventory.useAll(), "First use");
        expectEqual(List.of("Attack: Sword", "Empty: Potion"), inventory.useAll(), "Second use");
        expectEqual(EMPTY_QUANTITY, potion.getQuantity(), "Potion quantity after use");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity after use");
    }

    private static void testNullAddAndRemove() {
        Inventory inventory = new Inventory();
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        inventory.add(potion);

        expectEqual(false, inventory.add(null), "Adding null");
        expectEqual(false, inventory.removeByCode(null), "Removing null code");
        expectEqual(SINGLE_ITEM, inventory.getSize(), "Size after null operations");
        expectEqual(Optional.of(potion), inventory.findByCode(POTION_CODE), "Item remains registered");
    }

    private static void testSameNameAndCaseSensitivity() {
        Inventory inventory = new Inventory();
        Item lowerCasePotion = new Potion("healing", POTION_NAME, SINGLE_ITEM);
        Item upperCasePotion = new Potion("Healing", POTION_NAME, SINGLE_ITEM);

        expectEqual(true, inventory.add(lowerCasePotion), "First code with shared name");
        expectEqual(true, inventory.add(upperCasePotion), "Second code with shared name");
        expectEqual(Optional.of(lowerCasePotion), inventory.findByCode("healing"), "Lowercase code");
        expectEqual(Optional.of(upperCasePotion), inventory.findByCode("Healing"), "Uppercase code");
        expectEqual(Optional.empty(), inventory.findByCode("HEALING"), "Different case is not equal");
        expectEqual(2, inventory.getSize(), "Both items are registered");
    }

    private static void testRemoveReaddAndClear() {
        Inventory inventory = new Inventory();
        Item firstSword = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);
        Item potion = new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM);
        Item replacementSword = new Weapon(SWORD_CODE, "Replacement sword", SINGLE_ITEM);
        inventory.add(firstSword);
        inventory.add(potion);

        expectEqual(true, inventory.removeByCode(SWORD_CODE), "Removing existing item");
        expectEqual(false, inventory.removeByCode(SWORD_CODE), "Removing absent item");
        expectEqual(true, inventory.add(replacementSword), "Re-adding removed code");
        expectEqual(List.of(POTION_CODE, SWORD_CODE), inventory.listCodes(), "Re-added code is last");

        inventory.clear();
        inventory.clear();
        expectEqual(0, inventory.getSize(), "Size after repeated clear");
        expectEqual(List.of(), inventory.listCodes(), "Codes after clear");
    }

    private static void testNegativeQuantity() {
        Item item = new Item("negative", "Negative quantity", -5);

        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative constructor quantity");
        item.setQuantity(-10);
        expectEqual(EMPTY_QUANTITY, item.getQuantity(), "Negative setter quantity");
        item.setQuantity(SINGLE_ITEM);
        expectEqual(SINGLE_ITEM, item.getQuantity(), "Positive setter quantity");
    }

    private static void testImmutableCodeSnapshot() {
        Inventory inventory = new Inventory();
        inventory.add(new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM));
        inventory.add(new Potion(POTION_CODE, POTION_NAME, SINGLE_ITEM));
        List<String> snapshot = inventory.listCodes();

        expectEqual(List.of(SWORD_CODE, POTION_CODE), snapshot, "Initial snapshot contents");
        expectThrows(
                UnsupportedOperationException.class,
                () -> snapshot.add("shield"),
                "Snapshot cannot be modified"
        );

        inventory.removeByCode(SWORD_CODE);
        inventory.add(new Weapon("shield", "Shield", SINGLE_ITEM));
        expectEqual(List.of(SWORD_CODE, POTION_CODE), snapshot, "Snapshot after inventory changes");
        expectEqual(List.of(POTION_CODE, "shield"), inventory.listCodes(), "Current codes after changes");

        inventory.clear();
        expectEqual(List.of(SWORD_CODE, POTION_CODE), snapshot, "Snapshot after clear");
    }

    private static void testInvalidItemCodes() {
        expectThrows(
                IllegalArgumentException.class,
                () -> new Item(null, "Item", SINGLE_ITEM),
                "Null item code"
        );
        expectThrows(
                IllegalArgumentException.class,
                () -> new Item("", "Item", SINGLE_ITEM),
                "Empty item code"
        );
        expectThrows(
                IllegalArgumentException.class,
                () -> new Item("   ", "Item", SINGLE_ITEM),
                "Blank item code"
        );
    }

    private static void testNullItemName() {
        expectThrows(
                NullPointerException.class,
                () -> new Item("valid-code", null, SINGLE_ITEM),
                "Null item name"
        );
    }

    private static void testItemAndWeaponMessages() {
        Item item = new Item("book", "Book", SINGLE_ITEM);
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SINGLE_ITEM);

        expectEqual("Item: Book", item.use(), "Base item message");
        expectEqual("Attack: Sword", weapon.use(), "Weapon message");
        expectEqual(SINGLE_ITEM, weapon.getQuantity(), "Weapon quantity is unchanged");
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PASS " + name);
            return 0;
        } catch (AssertionError | RuntimeException exception) {
            System.err.println("FAIL " + name + ": " + exception.getMessage());
            return 1;
        }
    }

    private static void expectEqual(Object expected, Object actual, String context) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(context + ": expected " + expected + ", got " + actual);
        }
    }

    private static <T extends Exception> void expectThrows(
            Class<T> expectedType,
            Runnable action,
            String context
    ) {
        try {
            action.run();
        } catch (Exception exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }

            throw new AssertionError(
                    context + ": expected " + expectedType.getSimpleName()
                            + ", got " + exception.getClass().getSimpleName(),
                    exception
            );
        }

        throw new AssertionError(context + ": expected " + expectedType.getSimpleName());
    }
}
