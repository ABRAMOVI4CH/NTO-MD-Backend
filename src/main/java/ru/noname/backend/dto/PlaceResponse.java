package ru.noname.backend.dto;

import ru.noname.backend.entity.Place;

import java.util.UUID;

public record PlaceResponse(UUID id, String name) {

    public static PlaceResponse from(Place place) {
        return new PlaceResponse(place.getId(), place.getName());
    }
}
