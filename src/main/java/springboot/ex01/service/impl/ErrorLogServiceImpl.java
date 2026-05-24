package springboot.ex01.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import springboot.ex01.entity.ErrorLog;
import springboot.ex01.repository.ErrorLogRepository;
import springboot.ex01.service.ErrorLogService;

@Service
public class ErrorLogServiceImpl implements ErrorLogService {

    private final ErrorLogRepository errorLogRepository;

    public ErrorLogServiceImpl(ErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void save(ErrorLog errorLog) {
        errorLogRepository.save(errorLog);
    }
}

