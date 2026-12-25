package inventory;

public final class InventoryDemo {
    private static final String WEAPON_CODE = "sword";
    private static final String WEAPON_TITLE = "Sword";
    private static final String POTION_CODE = "healing";
    private static final String POTION_TITLE = "Potion";
    private static final int STARTING_QUANTITY = 1;

    private InventoryDemo() {
    }

    public static void main(String[] arguments) {
        Inventory backpack = new Inventory();
        Item sword = new Weapon(WEAPON_CODE, WEAPON_TITLE, STARTING_QUANTITY);
        Item healingPotion = new Potion(POTION_CODE, POTION_TITLE, STARTING_QUANTITY);

        backpack.add(sword);
        backpack.add(healingPotion);

        System.out.println(backpack.listCodes());
        System.out.println(backpack.useAll());
        System.out.println(backpack.useAll());
    }
}
