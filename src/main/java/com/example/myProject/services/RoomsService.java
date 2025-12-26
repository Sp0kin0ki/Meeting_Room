package com.example.myProject.services;

import java.util.List;

import com.example.myProject.dto.MeetingRoomDTO;
import com.example.myProject.entity.MeetingRoom;

public interface RoomsService {
    List<MeetingRoomDTO> getRooms(int count);
    List<MeetingRoomDTO> getFilteredRooms(
        Integer minPrice, Integer maxPrice,
        Integer minCapacity, Integer maxCapacity,
        Boolean available);

    MeetingRoom getById(Long id);

    MeetingRoom saveRoom(MeetingRoom room);

    MeetingRoom updateRoom(MeetingRoom room);

    void deleteRoom(Long id);
}
