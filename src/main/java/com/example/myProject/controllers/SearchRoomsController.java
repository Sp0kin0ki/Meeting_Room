package com.example.myProject.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.myProject.dto.MeetingRoomDTO;
import com.example.myProject.services.RoomsService;
import com.example.myProject.services.StaticService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class SearchRoomsController {
    private final RoomsService roomsService;
    private final StaticService staticService;
    public SearchRoomsController(RoomsService roomsService, StaticService staticService) {
        this.roomsService = roomsService;
        this.staticService = staticService;
    }

    @GetMapping("/search")
    public String searchRooms(
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) Integer maxCapacity,
            @RequestParam(required = false) Boolean available,
            Model model) {

        log.debug("Получение данных для страницы поиска");
        String slogan = staticService.getSlogan().getValue();
        
        List<MeetingRoomDTO> rooms = roomsService.getFilteredRooms(
            minPrice, maxPrice, minCapacity, maxCapacity, available
        );

        model.addAttribute("slogan", slogan);
        model.addAttribute("rooms", rooms);
        
        return "search_rooms_page";
    }


}
