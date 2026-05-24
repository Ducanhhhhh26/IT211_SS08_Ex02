package springboot.ex01.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex01.entity.Flight;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightNumber(String flightNumber);
}

