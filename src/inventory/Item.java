package inventory;

import java.util.Objects;

public class Item {
    private static final int MINIMUM_ALLOWED_QUANTITY = 0;

    private final String code;
    private final String name;
    private int quantity;

    public Item(String code, String name, int quantity) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Item code cannot be empty");
        }

        this.code = code;
        this.name = Objects.requireNonNull(name, "Item name must not be null");
        this.quantity = clampQuantity(quantity);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public final void setQuantity(int quantity) {
        this.quantity = clampQuantity(quantity);
    }

    public String use() {
        return String.format("Item: %s", name);
    }

    private static int clampQuantity(int value) {
        if (value < MINIMUM_ALLOWED_QUANTITY) {
            return MINIMUM_ALLOWED_QUANTITY;
        }

        return value;
    }
}
