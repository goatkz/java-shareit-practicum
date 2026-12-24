package ru.practicum.shareit.item.storage;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import ru.practicum.shareit.item.model.Item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InMemoryItemStorage implements ItemStorage {

    Map<Long, Item> items = new HashMap<>();
    AtomicLong idCounter = new AtomicLong(1);

    @Override
    public Item create(Item item) {
        item.setId(idCounter.getAndIncrement());
        items.put(item.getId(), item);
        return item;
    }

    @Override
    public Item update(Item item) {
        items.put(item.getId(), item);
        return item;
    }

    @Override
    public Item getById(Long id) {
        return items.get(id);
    }

    @Override
    public List<Item> getAllByOwner(Long ownerId) {
        List<Item> result = new ArrayList<>();

        for (Item item : items.values()) {
            if (item.getOwner().getId().equals(ownerId)) {
                result.add(item);
            }
        }

        return result;
    }

    @Override
    public List<Item> search(String text) {
        List<Item> result = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return result;
        }

        String searchText = text.toLowerCase(Locale.ROOT);

        for (Item item : items.values()) {
            if (Boolean.TRUE.equals(item.getAvailable())
                    && (item.getName().toLowerCase(Locale.ROOT).contains(searchText)
                    || item.getDescription().toLowerCase(Locale.ROOT).contains(searchText))) {
                result.add(item);
            }
        }

        return result;
    }
}