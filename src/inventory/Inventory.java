package inventory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Inventory {
    private final Map<String, Item> itemsByCode = new LinkedHashMap<>();

    public int getSize() {
        return itemsByCode.size();
    }

    public boolean add(Item item) {
        if (Objects.isNull(item) || itemsByCode.containsKey(item.getCode())) {
            return false;
        }

        itemsByCode.put(item.getCode(), item);
        return true;
    }

    public Optional<Item> findByCode(String code) {
        return Optional.ofNullable(itemsByCode.get(code));
    }

    public boolean removeByCode(String code) {
        return Objects.nonNull(itemsByCode.remove(code));
    }

    public List<String> listCodes() {
        return List.copyOf(itemsByCode.keySet());
    }

    public List<String> useAll() {
        List<String> messages = new ArrayList<>(itemsByCode.size());

        for (Item item : itemsByCode.values()) {
            messages.add(item.use());
        }

        return messages;
    }

    public void clear() {
        itemsByCode.clear();
    }
}
