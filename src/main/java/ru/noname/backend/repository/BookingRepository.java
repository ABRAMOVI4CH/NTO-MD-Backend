package ru.noname.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.noname.backend.entity.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByPlace_IdOrderByDateAsc(UUID placeId);

    boolean existsByPlace_IdAndDate(UUID placeId, LocalDate date);
}
