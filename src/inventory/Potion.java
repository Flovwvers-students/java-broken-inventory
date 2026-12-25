package inventory;

public final class Potion extends Item {
    private static final int EMPTY_STOCK = 0;
    private static final int DOSE_AMOUNT = 1;

    public Potion(String code, String name, int quantity) {
        super(code, name, quantity);
    }

    @Override
    public String use() {
        int currentQuantity = getQuantity();

        if (currentQuantity <= EMPTY_STOCK) {
            return String.format("Empty: %s", getName());
        }

        setQuantity(currentQuantity - DOSE_AMOUNT);
        return String.format("Drink: %s", getName());
    }
}
