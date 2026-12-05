package com.edutrack.edutrack.controller;

import com.edutrack.edutrack.model.StudentAttendanceSummary;
import com.edutrack.edutrack.service.AttendanceAnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AttendanceAnalyticsService service;

    public AnalyticsController(AttendanceAnalyticsService service) {
        this.service = service;
    }

    @GetMapping("/batches/{batchId}/attendance")
    public List<StudentAttendanceSummary> batchSummary(@PathVariable String batchId) {
        return service.summarize(batchId);
    }

    @GetMapping("/batches/{batchId}/at-risk")
    public List<StudentAttendanceSummary> atRisk(@PathVariable String batchId) {
        return service.summarize(batchId).stream()
                .filter(StudentAttendanceSummary::isAtRisk)
                .toList();
    }
} 