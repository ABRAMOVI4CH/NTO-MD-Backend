package ru.noname.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.noname.backend.dto.BookingResponse;
import ru.noname.backend.dto.CreateBookingRequest;
import ru.noname.backend.dto.CreatePlaceRequest;
import ru.noname.backend.dto.PlaceResponse;
import ru.noname.backend.service.BookingService;
import ru.noname.backend.service.PlaceService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
@Tag(name = "Places", description = "CRUD for places")
public class PlaceController {

    private final PlaceService placeService;
    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create place")
    @ApiResponse(responseCode = "201", description = "Created")
    public ResponseEntity<PlaceResponse> create(@RequestBody @Valid CreatePlaceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(placeService.create(request));
    }

    @GetMapping
    @Operation(summary = "List all places")
    @ApiResponse(responseCode = "200", description = "Success")
    public ResponseEntity<List<PlaceResponse>> list() {
        return ResponseEntity.ok(placeService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get place by id")
    @ApiResponse(responseCode = "200", description = "Success")
    @ApiResponse(responseCode = "404", description = "Not found")
    public ResponseEntity<PlaceResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(placeService.getById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete place")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Not found")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        placeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{placeId}/bookings")
    @Operation(summary = "List bookings by place")
    @ApiResponse(responseCode = "200", description = "Success")
    @ApiResponse(responseCode = "404", description = "Place not found")
    public ResponseEntity<List<BookingResponse>> listBookings(@PathVariable UUID placeId) {
        return ResponseEntity.ok(bookingService.findByPlaceId(placeId));
    }

    @PostMapping("/{placeId}/bookings")
    @Operation(summary = "Create booking for place")
    @ApiResponse(responseCode = "201", description = "Created, returns all bookings for this place")
    @ApiResponse(responseCode = "400", description = "Past date not allowed")
    @ApiResponse(responseCode = "404", description = "Place not found")
    public ResponseEntity<List<BookingResponse>> createBooking(
            @PathVariable UUID placeId,
            @RequestBody @Valid CreateBookingRequest request,
            Authentication authentication) {
        UUID employeeId = (authentication != null && authentication.getPrincipal() instanceof UUID id) ? id : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(placeId, request, employeeId));
    }

    @DeleteMapping("/{placeId}/bookings/{bookingId}")
    @Operation(summary = "Delete booking")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Booking or place not found")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable UUID placeId,
            @PathVariable UUID bookingId) {
        bookingService.delete(placeId, bookingId);
        return ResponseEntity.noContent().build();
    }
}
