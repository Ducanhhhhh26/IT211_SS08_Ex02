package springboot.ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import springboot.ex01.entity.ErrorLog;

public interface ErrorLogRepository extends JpaRepository<ErrorLog, Long> {
}

