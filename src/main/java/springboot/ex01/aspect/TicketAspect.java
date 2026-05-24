package springboot.ex01.aspect;

import java.time.LocalDateTime;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import springboot.ex01.dto.BookTicketRequest;
import springboot.ex01.entity.ErrorLog;
import springboot.ex01.exception.BusinessRuleViolationException;
import springboot.ex01.repository.TicketRepository;
import springboot.ex01.service.ErrorLogService;

@Aspect
@Component
public class TicketAspect {

    private final TicketRepository ticketRepository;
    private final ErrorLogService errorLogService;

    public TicketAspect(TicketRepository ticketRepository, ErrorLogService errorLogService) {
        this.ticketRepository = ticketRepository;
        this.errorLogService = errorLogService;
    }

    @Around("execution(* springboot.ex01.service.TicketService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] instanceof BookTicketRequest request) {
            BookTicketRequest sanitizedRequest = new BookTicketRequest(
                    request.getFlightNumber() == null ? null : request.getFlightNumber().trim(),
                    request.getPassengerName() == null ? null : request.getPassengerName().trim().toUpperCase()
            );
            args[0] = sanitizedRequest;
        }
        return joinPoint.proceed(args);
    }

    @Before("execution(* springboot.ex01.service.TicketService.cancelTicket(..)) && args(ticketId)")
    public void blockCancellationWhenFlightIsTooClose(Long ticketId) {
        ticketRepository.findDepartureTimeByTicketId(ticketId)
                .ifPresent(departureTime -> {
                    if (departureTime.isBefore(LocalDateTime.now().plusHours(24))) {
                        BusinessRuleViolationException exception = new BusinessRuleViolationException(
                                "Không thể hủy vé trong vòng 24 giờ trước giờ bay.");
                        logError("TicketService.cancelTicket(..)", exception);
                        throw exception;
                    }
                });
    }

    @AfterThrowing(pointcut = "execution(* springboot.ex01.service..*(..))", throwing = "ex")
    public void logServiceFailure(JoinPoint joinPoint, Exception ex) {
        logError(joinPoint.getSignature().toShortString(), ex);
    }

    private void logError(String methodName, Exception exception) {
        ErrorLog errorLog = ErrorLog.builder()
                .timestamp(LocalDateTime.now())
                .methodName(methodName)
                .exceptionMessage(exception.getMessage())
                .build();
        errorLogService.save(errorLog);
    }
}

