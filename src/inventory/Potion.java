package inventory;

public final class Potion extends Item {
    private static final int EMPTY_QUANTITY = 0;
    private static final int SINGLE_DOSE = 1;

    public Potion(String code, String name, int quantity) {
        super(code, name, quantity);
    }

    @Override
    public String use() {
        int currentQuantity = getQuantity();

        if (currentQuantity > EMPTY_QUANTITY) {
            setQuantity(currentQuantity - SINGLE_DOSE);
            return "Drink: " + getName();
        }

        return "Empty: " + getName();
    }
}
