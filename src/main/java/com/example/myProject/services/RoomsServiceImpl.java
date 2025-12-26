package com.example.myProject.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.example.myProject.dto.MeetingRoomDTO;
import com.example.myProject.entity.MeetingRoom;
import com.example.myProject.repositories.RoomsRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RoomsServiceImpl implements RoomsService{
    private final RoomsRepository roomsRepository;
    private final ModelMapper mapper;

    public RoomsServiceImpl(RoomsRepository roomsRepository, ModelMapper mapper) {
        this.roomsRepository = roomsRepository;
        this.mapper = mapper;
    }
    
    @Override
    public List<MeetingRoomDTO> getRooms(int count) {
        log.info("Поиск самых дешевых комнат");
        Pageable pageable = PageRequest.of(0, count);
        List<MeetingRoom> rooms = roomsRepository.findByOrderByCostAsc(pageable);
        return rooms.stream()
                .map(room -> mapper.map(room, MeetingRoomDTO.class))
                .collect(Collectors.toList());
    }
    
    @Override
    @Cacheable(value = "rooms", key = "'all'")
    public List<MeetingRoomDTO> getFilteredRooms(
            Integer minPrice, Integer maxPrice,
            Integer minCapacity, Integer maxCapacity,
            Boolean available) {
        
        List<MeetingRoom> allRooms = roomsRepository.findAll();
        log.info("Запрос к базе, кэш пуст!");
        return allRooms.stream()
            .filter(room -> minPrice == null || room.getCost() >= minPrice)
            .filter(room -> maxPrice == null || room.getCost() <= maxPrice)
            .filter(room -> minCapacity == null || room.getCapacity() >= minCapacity)
            .filter(room -> maxCapacity == null || room.getCapacity() <= maxCapacity)
            .filter(room -> available == null || room.getIsAvailable() == available)
            .map(room -> mapper.map(room, MeetingRoomDTO.class))
            .collect(Collectors.toList());
    }

    @Override
    public MeetingRoom getById(Long id) {
        Optional<MeetingRoom> room = roomsRepository.findById(id);
        return room.get();
    }

    @Override
    @CacheEvict(cacheNames = "rooms", allEntries = true)
    public MeetingRoom saveRoom(MeetingRoom room) {
        return roomsRepository.save(room);
    }

    @Override
    @CacheEvict(cacheNames = "rooms", allEntries = true)
    public MeetingRoom updateRoom(MeetingRoom room) {
        log.info("Кэш очищен");
        return roomsRepository.save(room);
    }

    @Override
    @CacheEvict(cacheNames = "rooms", allEntries = true)
    public void deleteRoom(Long id) {
        roomsRepository.deleteById(id);
    }
}
