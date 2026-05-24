# Ex02 - Ticket Booking AOP Demo

## Endpoints

- `POST /api/tickets/book`
  - Body:
    ```json
    { "flightNumber": "VN123", "passengerName": " john doe " }
    ```
  - The service trims and uppercases `passengerName` before booking.

- `POST /api/tickets/cancel/{ticketId}`
  - Blocks cancellation if the flight departs in less than 24 hours.

## Notes

- Blank or null `passengerName` values are rejected in the controller with Bean Validation.
- Service failures are stored in `error_logs` through an `@AfterThrowing` aspect.
- Main runtime datasource is MySQL; tests use H2 in MySQL mode.

