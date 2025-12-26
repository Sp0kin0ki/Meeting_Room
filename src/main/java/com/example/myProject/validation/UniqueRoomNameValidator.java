package com.example.myProject.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import com.example.myProject.repositories.RoomsRepository;

@Component
public class UniqueRoomNameValidator implements ConstraintValidator<UniqueRoomName, String> {
    private final RoomsRepository roomsRepository;

    public UniqueRoomNameValidator(RoomsRepository roomsRepository) {
        this.roomsRepository = roomsRepository;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return roomsRepository.findByName(value).isEmpty();
    }
}
