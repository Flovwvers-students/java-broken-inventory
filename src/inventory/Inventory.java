package inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Inventory {
    private final Map<String, Item> storage;

    public Inventory() {
        this.storage = new LinkedHashMap<>();
    }

    public int getSize() {
        return storage.size();
    }

    public boolean add(Item item) {
        if (item == null) {
            return false;
        }

        return storage.putIfAbsent(item.getCode(), item) == null;
    }

    public Optional<Item> findByCode(String code) {
        if (code == null) {
            return Optional.empty();
        }

        Item foundItem = storage.get(code);
        return Optional.ofNullable(foundItem);
    }

    public boolean removeByCode(String code) {
        if (code == null) {
            return false;
        }

        return storage.remove(code) != null;
    }

    public List<String> listCodes() {
        List<String> codes = new ArrayList<>(storage.keySet());
        return Collections.unmodifiableList(codes);
    }

    public List<String> useAll() {
        List<String> results = new ArrayList<>(storage.size());

        for (Item currentItem : storage.values()) {
            results.add(currentItem.use());
        }

        return results;
    }

    public void clear() {
        storage.clear();
    }
}
