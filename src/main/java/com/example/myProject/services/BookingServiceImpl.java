package com.example.myProject.services;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myProject.dto.BookingRequestDto;
import com.example.myProject.entity.Booking;
import com.example.myProject.entity.MeetingRoom;
import com.example.myProject.entity.User;
import com.example.myProject.enums.BookingStatus;
import com.example.myProject.repositories.BookingRepository;
import com.example.myProject.repositories.RoomsRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final RoomsRepository roomsRepository;
    private final AuthService authService;

    public BookingServiceImpl(BookingRepository bookingRepository, RoomsRepository roomsRepository,
            AuthService authService) {
        this.bookingRepository = bookingRepository;
        this.roomsRepository = roomsRepository;
        this.authService = authService;
    }

    @Override
    @Transactional
    public Booking createBooking(String userId, BookingRequestDto bookingRequestDto) {
        log.info("Создание бронирования для пользователя {} и комнаты {}", 
                 userId, bookingRequestDto.getRoomId());
        
        MeetingRoom room = roomsRepository.findById(bookingRequestDto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Комната не найдена"));
        
        if (!room.getIsAvailable()) {
            throw new RuntimeException("Комната недоступна для бронирования");
        }
        
        isValidBookingTime(bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime());
        
        if (isHasBooking(room.getId(), bookingRequestDto.getStartTime(), bookingRequestDto.getEndTime())) {
            throw new RuntimeException("Комната уже забронирована на это время");
        }
        
        User user = authService.getUserById(userId);
        
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setMeetingRoom(room);
        booking.setStartTime(bookingRequestDto.getStartTime());
        booking.setEndTime(bookingRequestDto.getEndTime());
        booking.setStatus(BookingStatus.CONFIRMED);
        log.info(userId, user.toString(), booking.toString());
        
        Booking savedBooking = bookingRepository.save(booking);
        log.info("Бронирование создано: ID {}", savedBooking.getId());
        
        return savedBooking;
    }

    @Override
    public void isValidBookingTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (!startTime.isBefore(endTime) || startTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Начальное время находится в прошлом или начальное время позже конечного!");
        } 
        
        Duration duration = Duration.between(startTime, endTime);
        if (duration.toMinutes() < 30 || duration.toHours() > 6) {
            throw new RuntimeException("Минимальное время бронирования - 30 минут, максимальное - 6 часов!");
        }
        
    }

    @Override
    public boolean isHasBooking(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {

         List<Booking> overlapping = bookingRepository.findBookingsRoom(
                roomId, startTime, endTime);
        return !overlapping.isEmpty();
    }

    @Override
    public List<Booking> getUserBookings(String userId) {
        return bookingRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public Booking cancelBooking(Long bookingId, String userId) {
        log.info("Отмена бронирования ID: {} пользователем ID: {}", bookingId, userId);
        
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронирование не найдено"));
        
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Это не ваше бронирование");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(booking.getStartTime())) {
            throw new RuntimeException("Нельзя отменить начавшееся бронирование");
        }
        
        booking.setStatus(BookingStatus.CANCELLED);
        
        return bookingRepository.save(booking);
    }

    
}
