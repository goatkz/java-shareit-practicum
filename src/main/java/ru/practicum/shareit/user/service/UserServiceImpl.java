package ru.practicum.shareit.user.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.exception.ValidationException;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.storage.UserStorage;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {

    UserStorage userStorage;

    @Override
    public User create(User user) {
        checkEmailIsUnique(user.getEmail(), null);
        return userStorage.create(user);
    }

    @Override
    public User update(User user) {
        User oldUser = getById(user.getId());

        if (user.getName() != null) {
            if (user.getName().isBlank()) {
                throw new ValidationException("Имя не может быть пустым");
            }
            oldUser.setName(user.getName());
        }

        if (user.getEmail() != null) {
            if (user.getEmail().isBlank()
                    || !user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                throw new ValidationException("Некорректный формат электронной почты");
            }
            checkEmailIsUnique(user.getEmail(), user.getId());
            oldUser.setEmail(user.getEmail());
        }

        return userStorage.update(oldUser);
    }

    @Override
    public User getById(Long id) {
        User user = userStorage.getById(id);

        if (user == null) {
            throw new NotFoundException("Пользователь с id " + id + " не найден");
        }

        return user;
    }

    @Override
    public List<User> getAll() {
        return userStorage.getAll();
    }

    @Override
    public void delete(Long id) {
        getById(id);
        userStorage.delete(id);
    }

    private void checkEmailIsUnique(String email, Long userId) {
        for (User user : userStorage.getAll()) {
            if (user.getEmail().equalsIgnoreCase(email)
                    && !user.getId().equals(userId)) {
                throw new ConflictException("Пользователь с таким email уже существует");
            }
        }
    }
}