package inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Inventory {
    private final Map<String, Item> itemsByCode = new LinkedHashMap<>();

    public int getSize() {
        return itemsByCode.size();
    }

    public boolean add(Item item) {
        if (item == null || itemsByCode.containsKey(item.getCode())) {
            return false;
        }

        itemsByCode.put(item.getCode(), item);
        return true;
    }

    public Optional<Item> findByCode(String code) {
        return Optional.ofNullable(itemsByCode.get(code));
    }

    public boolean removeByCode(String code) {
        if (code == null || !itemsByCode.containsKey(code)) {
            return false;
        }

        itemsByCode.remove(code);
        return true;
    }

    public List<String> listCodes() {
        return Collections.unmodifiableList(new ArrayList<>(itemsByCode.keySet()));
    }

    public List<String> useAll() {
        List<String> results = new ArrayList<>(itemsByCode.size());

        for (Item item : itemsByCode.values()) {
            results.add(item.use());
        }

        return results;
    }

    public void clear() {
        itemsByCode.clear();
    }
}
