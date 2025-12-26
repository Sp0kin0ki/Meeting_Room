package com.example.myProject.controllers;

import com.example.myProject.dto.BookingRequestDto;
import com.example.myProject.entity.Booking;
import com.example.myProject.entity.User;
import com.example.myProject.services.AuthService;
import com.example.myProject.services.BookingService;
import com.example.myProject.services.RoomsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/bookings")
public class BookingController {
    
    private final BookingService bookingService;
    private final AuthService authService;
    private final RoomsService roomsService;
    
    @GetMapping
    public String myBookings(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        String username = principal.getName();
        log.debug("Отображение бронирований для пользователя: {}", username);
        
        try {
            var user = authService.getUser(username);
            
            List<Booking> bookings = bookingService.getUserBookings(user.getId());
            
            model.addAttribute("bookings", bookings);
            model.addAttribute("username", username);
            
            model.addAttribute("totalCount", bookings.size());
            
        } catch (Exception e) {
            log.error("Ошибка при получении бронирований", e);
            model.addAttribute("errorMessage", "Не удалось загрузить список бронирований");
        }
        
        return "booking_list";
    }
    
    @PostMapping("/{bookingId}/cancel")
    public String cancelBooking(@PathVariable Long bookingId,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        try {
            String username = principal.getName();
            var user = authService.getUser(username);
            
            bookingService.cancelBooking(bookingId, user.getId());
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Бронирование успешно отменено");
            
        } catch (RuntimeException e) {
            log.error("Ошибка при отмене бронирования", e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            log.error("Ошибка при отмене бронирования", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Произошла ошибка при отмене бронирования");
        }
        
        return "redirect:/bookings";
    }
    

    @GetMapping("/create/{roomId}")
    public String createBookingForm(@PathVariable Long roomId,
                                Principal principal,
                                Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        var room = roomsService.getById(roomId);
        model.addAttribute("room", room);
        
        BookingRequestDto bookingRequest = new BookingRequestDto();
        bookingRequest.setRoomId(roomId);
        model.addAttribute("bookingRequest", bookingRequest);
        
        return "booking_create";
    }

    @PostMapping("/create")
    public String createBooking(@Valid @ModelAttribute BookingRequestDto bookingRequest,
                               BindingResult bindingResult,
                               Principal principal,
                               RedirectAttributes redirectAttributes) {
        
        if (principal == null) {
            return "redirect:/login";
        }
        
        log.info("Попытка создания бронирования для комнаты {} пользователем {}",
                bookingRequest.getRoomId(), principal.getName());
        
        if (bindingResult.hasErrors()) {
            log.warn("Ошибки валидации при создании бронирования: {}", bindingResult.getAllErrors());
            
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.bookingRequest", 
                                                bindingResult);
            redirectAttributes.addFlashAttribute("bookingRequest", bookingRequest);
            
            try {
                var room = roomsService.getById(bookingRequest.getRoomId());
                redirectAttributes.addFlashAttribute("room", room);
            } catch (Exception e) {
                log.error("Не удалось получить информацию о комнате", e);
            }
            
            return "redirect:/bookings/create/" + bookingRequest.getRoomId();
        }
        
        try {
            String username = principal.getName();
            User user = authService.getUser(username);
            
            Booking booking = bookingService.createBooking(user.getId(), bookingRequest);
            
            String formattedDate = booking.getStartTime().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Комната успешно забронирована на " + formattedDate + "!");
            
            log.info("Бронирование создано: ID {} для пользователя {}", 
                    booking.getId(), username);
            
            return "redirect:/bookings";
            
        } catch (RuntimeException e) {
            log.error("Ошибка при создании бронирования: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            
            redirectAttributes.addFlashAttribute("bookingRequest", bookingRequest);
            try {
                var room = roomsService.getById(bookingRequest.getRoomId());
                redirectAttributes.addFlashAttribute("room", room);
            } catch (Exception ex) {
            }
            
            return "redirect:/bookings/create/" + bookingRequest.getRoomId();
            
        } catch (Exception e) {
            log.error("Неожиданная ошибка при создании бронирования", e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Произошла ошибка при бронировании. Пожалуйста, попробуйте снова.");
            
            return "redirect:/bookings/create/" + bookingRequest.getRoomId();
        }
    }
}