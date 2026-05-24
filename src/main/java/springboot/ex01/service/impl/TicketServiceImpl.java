package springboot.ex01.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import springboot.ex01.dto.BookTicketRequest;
import springboot.ex01.dto.TicketResponse;
import springboot.ex01.entity.Flight;
import springboot.ex01.entity.Ticket;
import springboot.ex01.entity.TicketStatus;
import springboot.ex01.exception.FlightNotFoundException;
import springboot.ex01.exception.NoAvailableSeatsException;
import springboot.ex01.exception.TicketNotFoundException;
import springboot.ex01.repository.FlightRepository;
import springboot.ex01.repository.TicketRepository;
import springboot.ex01.service.TicketService;

@Service
public class TicketServiceImpl implements TicketService {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;

    public TicketServiceImpl(FlightRepository flightRepository, TicketRepository ticketRepository) {
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Transactional
    public TicketResponse bookTicket(BookTicketRequest request) {
        String flightNumber = request.getFlightNumber() == null ? null : request.getFlightNumber().trim();
        Flight flight = flightRepository.findByFlightNumber(flightNumber)
                .orElseThrow(() -> new FlightNotFoundException("Không tìm thấy chuyến bay: " + flightNumber));

        if (flight.getAvailableSeats() == null || flight.getAvailableSeats() <= 0) {
            throw new NoAvailableSeatsException("Chuyến bay " + flightNumber + " đã hết vé.");
        }

        Ticket ticket = Ticket.builder()
                .passengerName(request.getPassengerName())
                .flightId(flight.getId())
                .status(TicketStatus.BOOKED)
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        return new TicketResponse(
                savedTicket.getId(),
                savedTicket.getPassengerName(),
                savedTicket.getFlightId(),
                flight.getFlightNumber(),
                savedTicket.getStatus().name()
        );
    }

    @Override
    @Transactional
    public TicketResponse cancelTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Không tìm thấy vé có id = " + ticketId));

        Flight flight = flightRepository.findById(ticket.getFlightId())
                .orElseThrow(() -> new FlightNotFoundException("Không tìm thấy chuyến bay của vé id = " + ticketId));

        if (ticket.getStatus() == TicketStatus.CANCELED) {
            throw new IllegalStateException("Vé đã được hủy trước đó.");
        }

        ticket.setStatus(TicketStatus.CANCELED);
        ticketRepository.save(ticket);

        flight.setAvailableSeats(flight.getAvailableSeats() + 1);
        flightRepository.save(flight);

        return new TicketResponse(
                ticket.getId(),
                ticket.getPassengerName(),
                ticket.getFlightId(),
                flight.getFlightNumber(),
                ticket.getStatus().name()
        );
    }
}


