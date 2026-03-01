package ru.noname.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.noname.backend.entity.Session;

import java.util.Optional;
import java.util.UUID;

public interface SessionRepository extends JpaRepository<Session, UUID> {

    Optional<Session> findByRefreshToken(String refreshToken);
}
