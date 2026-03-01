package ru.noname.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.noname.backend.dto.CreatePlaceRequest;
import ru.noname.backend.exception.NotFoundException;
import ru.noname.backend.dto.PlaceResponse;
import ru.noname.backend.entity.Place;
import ru.noname.backend.repository.PlaceRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlaceService {

    private final PlaceRepository placeRepository;

    @Transactional
    public PlaceResponse create(CreatePlaceRequest request) {
        Place place = new Place();
        place.setName(request.name());
        return PlaceResponse.from(placeRepository.save(place));
    }

    public List<PlaceResponse> findAll() {
        return placeRepository.findAll().stream().map(PlaceResponse::from).toList();
    }

    public PlaceResponse getById(UUID id) {
        Place place = placeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Place not found"));
        return PlaceResponse.from(place);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!placeRepository.existsById(id)) {
            throw new NotFoundException("Place not found");
        }
        placeRepository.deleteById(id);
    }
}
