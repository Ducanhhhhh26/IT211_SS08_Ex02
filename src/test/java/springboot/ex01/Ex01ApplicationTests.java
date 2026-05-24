package springboot.ex01;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import springboot.ex01.entity.Flight;
import springboot.ex01.entity.Ticket;
import springboot.ex01.entity.TicketStatus;
import springboot.ex01.repository.ErrorLogRepository;
import springboot.ex01.repository.FlightRepository;
import springboot.ex01.repository.TicketRepository;

@SpringBootTest
class Ex01ApplicationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ErrorLogRepository errorLogRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        errorLogRepository.deleteAll();
        ticketRepository.deleteAll();
        flightRepository.deleteAll();
    }

    @Test
    void bookTicket_shouldTrimAndUppercasePassengerName() throws Exception {
        flightRepository.save(Flight.builder()
                .flightNumber("VN123")
                .departureTime(LocalDateTime.now().plusDays(2))
                .availableSeats(5)
                .build());

        mockMvc.perform(post("/api/tickets/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"flightNumber":"VN123","passengerName":" john doe "}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passengerName").value("JOHN DOE"))
                .andExpect(jsonPath("$.flightNumber").value("VN123"))
                .andExpect(jsonPath("$.status").value("BOOKED"));

        Ticket savedTicket = ticketRepository.findAll().get(0);
        assertThat(savedTicket.getPassengerName()).isEqualTo("JOHN DOE");
        assertThat(flightRepository.findByFlightNumber("VN123").orElseThrow().getAvailableSeats()).isEqualTo(4);
    }

    @Test
    void bookTicket_shouldRejectBlankPassengerName() throws Exception {
        flightRepository.save(Flight.builder()
                .flightNumber("VN124")
                .departureTime(LocalDateTime.now().plusDays(2))
                .availableSeats(5)
                .build());

        mockMvc.perform(post("/api/tickets/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"flightNumber":"VN124","passengerName":""}
                                """))
                .andExpect(status().isBadRequest());

        assertThat(ticketRepository.count()).isZero();
    }

    @Test
    void cancelTicket_shouldBlockWhenDepartureLessThan24Hours() throws Exception {
        Flight flight = flightRepository.save(Flight.builder()
                .flightNumber("VN125")
                .departureTime(LocalDateTime.now().plusHours(10))
                .availableSeats(5)
                .build());

        Ticket ticket = ticketRepository.save(Ticket.builder()
                .passengerName("NGUYEN VAN A")
                .flightId(flight.getId())
                .status(TicketStatus.BOOKED)
                .build());

        mockMvc.perform(post("/api/tickets/cancel/{ticketId}", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Không thể hủy vé trong vòng 24 giờ trước giờ bay."));

        assertThat(ticketRepository.findById(ticket.getId()).orElseThrow().getStatus()).isEqualTo(TicketStatus.BOOKED);
        assertThat(errorLogRepository.count()).isEqualTo(1);
    }

    @Test
    void cancelTicket_shouldSucceedWhenFlightIsMoreThan24HoursAway() throws Exception {
        Flight flight = flightRepository.save(Flight.builder()
                .flightNumber("VN126")
                .departureTime(LocalDateTime.now().plusHours(30))
                .availableSeats(5)
                .build());

        Ticket ticket = ticketRepository.save(Ticket.builder()
                .passengerName("NGUYEN VAN B")
                .flightId(flight.getId())
                .status(TicketStatus.BOOKED)
                .build());

        mockMvc.perform(post("/api/tickets/cancel/{ticketId}", ticket.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"));

        assertThat(ticketRepository.findById(ticket.getId()).orElseThrow().getStatus()).isEqualTo(TicketStatus.CANCELED);
        assertThat(flightRepository.findById(flight.getId()).orElseThrow().getAvailableSeats()).isEqualTo(6);
        assertThat(errorLogRepository.count()).isZero();
    }
}
