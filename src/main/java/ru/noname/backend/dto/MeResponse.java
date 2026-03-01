package ru.noname.backend.dto;

import java.time.Instant;
import java.util.UUID;

public record MeResponse(UUID id, String name, String role, UUID placeId, String placeName, Instant createdAt) {
}
