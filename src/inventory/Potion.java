package inventory;

public final class Potion extends Item {
    private static final int EMPTY_QUANTITY = 0;
    private static final int QUANTITY_PER_USE = 1;

    public Potion(String code, String name, int quantity) {
        super(code, name, quantity);
    }

    @Override
    public String use() {
        int quantity = getQuantity();

        if (quantity == EMPTY_QUANTITY) {
            return "Empty: " + getName();
        }

        setQuantity(quantity - QUANTITY_PER_USE);
        return "Drink: " + getName();
    }
}
