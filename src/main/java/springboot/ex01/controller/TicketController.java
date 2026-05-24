package springboot.ex01.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springboot.ex01.dto.BookTicketRequest;
import springboot.ex01.dto.TicketResponse;
import springboot.ex01.service.TicketService;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/book")
    public ResponseEntity<TicketResponse> bookTicket(@Valid @RequestBody BookTicketRequest request) {
        return ResponseEntity.ok(ticketService.bookTicket(request));
    }

    @PostMapping("/cancel/{ticketId}")
    public ResponseEntity<TicketResponse> cancelTicket(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketService.cancelTicket(ticketId));
    }
}

