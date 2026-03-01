package ru.noname.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.noname.backend.entity.Place;

import java.util.UUID;

public interface PlaceRepository extends JpaRepository<Place, UUID> {
}
