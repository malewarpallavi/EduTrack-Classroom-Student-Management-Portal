package com.edutrack.edutrack.controller;

import com.edutrack.edutrack.model.Attendance;
import com.edutrack.edutrack.model.Student;
import com.edutrack.edutrack.repository.AttendanceRepository;
import com.edutrack.edutrack.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;

    public AttendanceController(AttendanceRepository attendanceRepository,
                                StudentRepository studentRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
    }

    // Mark (or correct) attendance for one student on one day
    @PostMapping
    public Attendance mark(@Valid @RequestBody Attendance request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Student does not exist: " + request.getStudentId()));

        if (!student.getBatchId().equals(request.getBatchId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Student does not belong to this batch");
        }

        // Upsert: if a record exists for this student and day, update its status
        Attendance record = attendanceRepository
                .findByStudentIdAndDate(request.getStudentId(), request.getDate())
                .orElse(request);
        record.setStatus(request.getStatus());
        return attendanceRepository.save(record);
    }

    // Attendance for a whole batch on a given day
    @GetMapping
    public List<Attendance> getByBatchAndDate(
            @RequestParam String batchId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return attendanceRepository.findByBatchIdAndDate(batchId, date);
    }
}