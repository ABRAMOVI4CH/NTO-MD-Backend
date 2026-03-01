package ru.noname.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.noname.backend.entity.Employee;

import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByName(String name);

    boolean existsByName(String name);

    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.place WHERE e.id = :id")
    Optional<Employee> findByIdWithPlace(@Param("id") UUID id);
}
