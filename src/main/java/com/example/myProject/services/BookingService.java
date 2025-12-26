package com.example.myProject.services;

import java.time.LocalDateTime;
import java.util.List;

import com.example.myProject.dto.BookingRequestDto;
import com.example.myProject.entity.Booking;

public interface BookingService {

    public Booking createBooking(String userId, BookingRequestDto bookingRequestDto);

    public void isValidBookingTime(LocalDateTime startTime, LocalDateTime endTime);

    public boolean isHasBooking(Long roomId, LocalDateTime startTime, LocalDateTime endTime);

    public List<Booking> getUserBookings(String userId);

    public Booking cancelBooking(Long bookingId, String UserId);
}
