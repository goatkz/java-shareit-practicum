package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ItemDto {

    Long id;

    @NotBlank(message = "Название вещи не может быть пустым")
    String name;

    @NotBlank(message = "Описание вещи не может быть пустым")
    String description;

    @NotNull(message = "Необходимо указать доступность вещи")
    Boolean available;

    Long requestId;
}