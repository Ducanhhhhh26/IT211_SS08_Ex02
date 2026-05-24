package springboot.ex01.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import springboot.ex01.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("""
            select f.departureTime
            from Ticket t
            join Flight f on f.id = t.flightId
            where t.id = :ticketId
            """)
    Optional<LocalDateTime> findDepartureTimeByTicketId(@Param("ticketId") Long ticketId);
}

