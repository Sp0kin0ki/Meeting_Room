package com.example.myProject.controllers;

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
public class ModeratorController {
    private RoomsService roomsService;

    public ModeratorController(RoomsService roomsService) {
        this.roomsService = roomsService;
    }

    @GetMapping("/change-room/{id}")
    public String changeRoomById(@PathVariable Long id, Model model) {
        log.info("Вызов контроллера изменения комнаты");
        
        MeetingRoom roomDto = roomsService.getById(id);

        model.addAttribute("roomDTO", roomDto);

        return "change_room";
    }

    @PostMapping("/change-room")
    public String changeRoom(@ModelAttribute MeetingRoomDTO roomDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        
        log.info("Попытка изменения данных комнаты {}",
                roomDTO.getName());

        if (bindingResult.hasErrors()) {
            log.warn("Ошибки валидации при изменении комнаты: {}", bindingResult.getAllErrors());
            
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.bookingRequest", 
                                                bindingResult);
            redirectAttributes.addFlashAttribute("room", roomDTO);
            
            try {
                var room = roomsService.getById(roomDTO.getId());
                redirectAttributes.addFlashAttribute("room", room);
            } catch (Exception e) {
                log.error("Не удалось получить информацию о комнате", e);
            }
            
            return "redirect:/bookings/create/" + roomDTO.getId();
        }

        try {
            
            MeetingRoom existingRoom = roomsService.getById(roomDTO.getId());
        
            existingRoom.setName(roomDTO.getName());
            existingRoom.setDescription(roomDTO.getDescription());
            existingRoom.setAddress(roomDTO.getAddress());
            existingRoom.setCapacity(roomDTO.getCapacity());
            existingRoom.setCost(roomDTO.getCost());
            existingRoom.setIsAvailable(roomDTO.getIsAvailable() != null ? roomDTO.getIsAvailable() : true);
            
            roomsService.updateRoom(existingRoom);

            log.info("Комната {} обновлена: ID {}", 
                    existingRoom.getName());
            
            return "redirect:/search";
            
        } catch (RuntimeException e) {
            log.error("Ошибка при обновлении комнаты: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            
            redirectAttributes.addFlashAttribute("roomDTO", roomDTO);
            try {
                var room = roomsService.getById(roomDTO.getId());
                redirectAttributes.addFlashAttribute("room", room);
            } catch (Exception ex) {
            }
            
            return "redirect:/change-room/" + roomDTO.getId();
            
        } catch (Exception e) {
            log.error("Неожиданная ошибка при обновлении комнаты", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Произошла ошибка при обновлении");
            
            return "redirect:/change-room/" + roomDTO.getId();
        }
    }
}
