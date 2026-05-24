package springboot.ex01.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {

    private Long ticketId;
    private String passengerName;
    private Long flightId;
    private String flightNumber;
    private String status;
}

