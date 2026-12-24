package ru.practicum.shareit.item.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemStorage;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.storage.UserStorage;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemServiceImpl implements ItemService {

    ItemStorage itemStorage;
    UserStorage userStorage;

    @Override
    public Item create(Item item, Long userId) {
        User owner = userStorage.getById(userId);

        if (owner == null) {
            throw new NotFoundException("Пользователь с id " + userId + " не найден");
        }

        item.setOwner(owner);
        return itemStorage.create(item);
    }

    @Override
    public Item update(Item item, Long userId) {
        Item existingItem = getById(item.getId());

        if (!existingItem.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Вещь не найдена");
        }

        if (item.getName() != null) {
            if (item.getName().isBlank()) {
                throw new ValidationException("Название вещи не может быть пустым");
            }
            existingItem.setName(item.getName());
        }

        if (item.getDescription() != null) {
            if (item.getDescription().isBlank()) {
                throw new ValidationException("Описание вещи не может быть пустым");
            }
            existingItem.setDescription(item.getDescription());
        }

        if (item.getAvailable() != null) {
            existingItem.setAvailable(item.getAvailable());
        }

        return itemStorage.update(existingItem);
    }

    @Override
    public Item getById(Long itemId) {
        Item item = itemStorage.getById(itemId);

        if (item == null) {
            throw new NotFoundException("Вещь с id " + itemId + " не найдена");
        }

        return item;
    }

    @Override
    public List<Item> getAllByOwner(Long userId) {
        if (userStorage.getById(userId) == null) {
            throw new NotFoundException("Пользователь с id " + userId + " не найден");
        }

        return itemStorage.getAllByOwner(userId);
    }

    @Override
    public List<Item> search(String text) {
        return itemStorage.search(text);
    }
}