package ru.noname.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.noname.backend.dto.BookingResponse;
import ru.noname.backend.dto.CreateBookingRequest;
import ru.noname.backend.entity.Booking;
import ru.noname.backend.entity.Employee;
import ru.noname.backend.entity.Place;
import ru.noname.backend.exception.AppException;
import ru.noname.backend.exception.ConflictException;
import ru.noname.backend.exception.NotFoundException;
import ru.noname.backend.repository.BookingRepository;
import ru.noname.backend.repository.EmployeeRepository;
import ru.noname.backend.repository.PlaceRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PlaceRepository placeRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<BookingResponse> findByPlaceId(UUID placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new NotFoundException("Place not found"));
        return bookingRepository.findByPlace_IdOrderByDateAsc(placeId).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public List<BookingResponse> create(UUID placeId, CreateBookingRequest request, UUID currentEmployeeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new NotFoundException("Place not found"));
        LocalDate date = request.date();
        if (date.isBefore(LocalDate.now())) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Cannot book for a past date");
        }
        if (bookingRepository.existsByPlace_IdAndDate(placeId, date)) {
            throw new ConflictException("This place is already booked for this date");
        }
        Booking booking = new Booking();
        booking.setPlace(place);
        booking.setDate(date);
        if (currentEmployeeId != null) {
            Employee employee = employeeRepository.findById(currentEmployeeId)
                    .orElse(null);
            booking.setEmployee(employee);
        }
        bookingRepository.save(booking);
        return bookingRepository.findByPlace_IdOrderByDateAsc(placeId).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public void delete(UUID placeId, UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found"));
        if (!booking.getPlace().getId().equals(placeId)) {
            throw new NotFoundException("Booking not found");
        }
        bookingRepository.delete(booking);
    }
}
