package inventory;

public final class Potion extends Item {
    private static final int EMPTY_QUANTITY = 0;

    public Potion(String code, String name, int quantity) {
        super(code, name, quantity);
    }

    @Override
    public String use() {
        int quantity = getQuantity();

        if (quantity == EMPTY_QUANTITY) {
            return "Empty: " + getName();
        }

        setQuantity(quantity - 1);
        return "Drink: " + getName();
    }
}
