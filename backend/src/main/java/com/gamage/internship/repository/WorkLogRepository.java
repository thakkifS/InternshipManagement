package com.gamage.internship.repository;

import com.gamage.internship.document.WorkLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkLogRepository extends MongoRepository<WorkLog, String> {
    List<WorkLog> findByInternId(String internId);
    List<WorkLog> findByInternIdAndDate(String internId, LocalDate date);
    List<WorkLog> findByTaskId(String taskId);
    List<WorkLog> findByDateBetween(LocalDate startDate, LocalDate endDate);
}
