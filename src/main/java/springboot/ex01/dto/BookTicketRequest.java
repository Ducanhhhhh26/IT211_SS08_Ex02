package springboot.ex01.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookTicketRequest {

    @NotBlank(message = "flightNumber không được để trống")
    private String flightNumber;

    @NotBlank(message = "passengerName không được để trống")
    private String passengerName;
}

