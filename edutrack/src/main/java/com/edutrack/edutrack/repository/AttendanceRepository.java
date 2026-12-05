package com.edutrack.edutrack.repository;

import com.edutrack.edutrack.model.Attendance;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends MongoRepository<Attendance, String> {
    List<Attendance> findByBatchIdAndDate(String batchId, LocalDate date);
    Optional<Attendance> findByStudentIdAndDate(String studentId, LocalDate date);
}