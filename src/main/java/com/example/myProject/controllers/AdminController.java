package com.example.myProject.controllers;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.myProject.dto.MeetingRoomDTO;
import com.example.myProject.entity.MeetingRoom;
import com.example.myProject.services.RoomsService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
public class AdminController {
    private final RoomsService roomsService;

    public AdminController(RoomsService roomsService) {
        this.roomsService = roomsService;
    }

    @GetMapping("/add-room")
    public String addRoomPage(Model model) {
        log.info("Отображение страницы добавления комнаты");
        model.addAttribute("meetingRoom", new MeetingRoom());
        return "add_room";
    }

    @PostMapping("/add-room")
    public String addRoomBtn(@ModelAttribute MeetingRoomDTO roomDTO,
            Principal principal,
            RedirectAttributes redirectAttributes,
            BindingResult bindingResult) {

        if (principal == null) {
            return "redirect:/login";
        }

        try {
            String username = principal.getName();

            if (bindingResult.hasErrors()) {
                redirectAttributes.addFlashAttribute("errors", bindingResult.getAllErrors());
                return "redirect:/add-room";
            }

            if (roomDTO.getName() == null || roomDTO.getName().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Название комнаты обязательно");
                return "redirect:/add-room";
            }

            if (roomDTO.getCapacity() == null || roomDTO.getCapacity() <= 0) {
                redirectAttributes.addFlashAttribute("errorMessage", "Вместимость должна быть больше 0");
                return "redirect:/add-room";
            }

            if (roomDTO.getCost() == null || roomDTO.getCost() < 0) {
                redirectAttributes.addFlashAttribute("errorMessage", "Стоимость должна быть больше 0");
                return "redirect:/add-room";
            }

            MeetingRoom meetingRoom = new MeetingRoom();
            meetingRoom.setName(roomDTO.getName());
            meetingRoom.setDescription(roomDTO.getDescription());
            meetingRoom.setAddress(roomDTO.getAddress());
            meetingRoom.setCapacity(roomDTO.getCapacity());
            meetingRoom.setCost(roomDTO.getCost());
            meetingRoom.setIsAvailable(roomDTO.getIsAvailable() != null ? roomDTO.getIsAvailable() : true);

            roomsService.saveRoom(meetingRoom);

            log.info("Пользователь {} добавил комнату: {}", username, roomDTO.getName());

            redirectAttributes.addFlashAttribute("successMessage",
                    "Комната '" + roomDTO.getName() + "' успешно добавлена!");

            return "redirect:/search";

        } catch (Exception e) {
            log.error("Ошибка при добавлении комнаты", e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при добавлении комнаты");
            return "redirect:/add-room";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteRoom(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("Контроллер delete вызван");
        try {
            roomsService.deleteRoom(id);
            redirectAttributes.addFlashAttribute("success",
                    "Комната успешно удалена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/search";
    }

}
