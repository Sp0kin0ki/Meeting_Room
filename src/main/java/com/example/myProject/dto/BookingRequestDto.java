package com.example.myProject.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class BookingRequestDto {
    
    @NotNull(message = "ID комнаты обязательно")
    private Long roomId;
    
    @NotNull(message = "Время начала обязательно")
    @Future(message = "Время начала должно быть в будущем")
    private LocalDateTime startTime;
    
    @NotNull(message = "Время окончания обязательно")
    @Future(message = "Время окончания должно быть в будущем")
    private LocalDateTime endTime;
    
    private String notes;    

    public BookingRequestDto(@NotNull(message = "ID комнаты обязательно") Long roomId,
            @NotNull(message = "Время начала обязательно") @Future(message = "Время начала должно быть в будущем") LocalDateTime startTime,
            @NotNull(message = "Время окончания обязательно") @Future(message = "Время окончания должно быть в будущем") LocalDateTime endTime,
            String notes) {
        this.roomId = roomId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
    }

    public BookingRequestDto() {
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    
}