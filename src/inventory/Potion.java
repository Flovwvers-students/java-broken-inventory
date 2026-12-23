package inventory;

public final class Potion extends Item {
    private static final int EMPTY_QUANTITY = 0;
    private static final int USE_STEP = 1;

    public Potion(String code, String name, int quantity) {
        super(code, name, quantity);
    }

    @Override
    public String use() {
        int currentQuantity = getQuantity();

        if (currentQuantity <= EMPTY_QUANTITY) {
            return "Empty: " + getName();
        }

        setQuantity(currentQuantity - USE_STEP);
        return "Drink: " + getName();
    }
}
