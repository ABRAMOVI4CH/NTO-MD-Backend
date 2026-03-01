package ru.noname.backend.dto;

import ru.noname.backend.entity.Booking;

import java.time.LocalDate;
import java.util.UUID;

public record BookingResponse(UUID id, UUID placeId, LocalDate date, String employeeName) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getPlace().getId(),
                booking.getDate(),
                booking.getEmployee() != null ? booking.getEmployee().getName() : null
        );
    }
}
