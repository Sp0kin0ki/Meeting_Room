package com.example.myProject.dto;

import com.example.myProject.validation.UniqueRoomName;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class MeetingRoomDTO {

    private Long id;

    @UniqueRoomName
    private String name;

    @Min(value = 1, message = "Стоимость должна быть положительным числом!")
    private Double cost;


    private String description;
    private String address;
    private Boolean isAvailable;

    @Min(value = 1, message = "Вместимость должна быть положительным числом!")
    private Integer capacity;

    public Boolean getIsAvailable() {
        return this.isAvailable;
    }
}
