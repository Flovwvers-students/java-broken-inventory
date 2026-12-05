package inventory;

public final class InventoryDemo {
    private static final int INITIAL_QUANTITY = 1;
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_NAME = "Sword";
    private static final String POTION_CODE = "healing";
    private static final String POTION_NAME = "Potion";

    private InventoryDemo() {
    }

    public static void main(String[] arguments) {
        Item weapon = new Weapon(WEAPON_CODE, WEAPON_NAME, INITIAL_QUANTITY);
        Item potion = new Potion(POTION_CODE, POTION_NAME, INITIAL_QUANTITY);
        Inventory inventory = new Inventory();

        inventory.add(weapon);
        inventory.add(potion);

        System.out.println(inventory.listCodes());
        System.out.println(inventory.useAll());
        System.out.println(inventory.useAll());
    }
}
