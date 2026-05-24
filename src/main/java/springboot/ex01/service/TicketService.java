package springboot.ex01.service;

import springboot.ex01.dto.BookTicketRequest;
import springboot.ex01.dto.TicketResponse;

public interface TicketService {

    TicketResponse bookTicket(BookTicketRequest request);

    TicketResponse cancelTicket(Long ticketId);
}

