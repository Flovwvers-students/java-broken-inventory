package inventory;

public final class InventoryDemo {
    private static final String SWORD_CODE = "sword";
    private static final String SWORD_NAME = "Sword";
    private static final int SWORD_QUANTITY = 1;
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";
    private static final int POTION_QUANTITY = 1;

    private InventoryDemo() {
    }

    public static void main(String[] arguments) {
        Inventory inventory = new Inventory();
        Item weapon = new Weapon(SWORD_CODE, SWORD_NAME, SWORD_QUANTITY);
        Item potion = new Potion(POTION_CODE, POTION_NAME, POTION_QUANTITY);

        inventory.add(weapon);
        inventory.add(potion);

        System.out.println(inventory.listCodes());
        System.out.println(inventory.useAll());
        System.out.println(inventory.useAll());
    }
}