package com.example.myProject.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.myProject.services.RoomsService;
import com.example.myProject.services.StaticService;

import org.springframework.ui.Model;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class HomeController {
    private final RoomsService roomsService;
    private final StaticService staticService;

    public HomeController(RoomsService roomsService, StaticService staticService) {
        this.roomsService = roomsService;
        this.staticService = staticService;
        log.info("RoomsService инициализирован");
    }

    @GetMapping("/")
    public String getSlogan(Model model) {
        log.debug("Получение данных для домашней страницы");
        String slogan = staticService.getSlogan().getValue();
        model.addAttribute("slogan", slogan);
        model.addAttribute("rooms", roomsService.getRooms(3));
        model.addAttribute("description", staticService.getDescription().getValue());

        return "first_page";
    }

}
