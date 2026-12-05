package com.edutrack.edutrack.service;

import com.edutrack.edutrack.model.Student;
import com.edutrack.edutrack.model.StudentAttendanceSummary;
import com.edutrack.edutrack.repository.StudentRepository;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AttendanceAnalyticsService {

    private static final double AT_RISK_THRESHOLD = 75.0;

    private final MongoTemplate mongoTemplate;
    private final StudentRepository studentRepository;

    public AttendanceAnalyticsService(MongoTemplate mongoTemplate, StudentRepository studentRepository) {
        this.mongoTemplate = mongoTemplate;
        this.studentRepository = studentRepository;
    }

    public List<StudentAttendanceSummary> summarize(String batchId) {
        // Group attendance records per student: total days, and days PRESENT or LATE
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("batchId").is(batchId)),
                Aggregation.group("studentId")
                        .count().as("total")
                        .sum(org.springframework.data.mongodb.core.aggregation.ConditionalOperators
                                .when(Criteria.where("status").in("PRESENT", "LATE"))
                                .then(1).otherwise(0)).as("attended")
        );

        AggregationResults<Document> results =
                mongoTemplate.aggregate(agg, "attendance", Document.class);

        Map<String, Document> byStudent = new HashMap<>();
        for (Document d : results.getMappedResults()) {
            byStudent.put(d.getString("_id"), d);
        }

        List<StudentAttendanceSummary> out = new ArrayList<>();
        for (Student s : studentRepository.findByBatchId(batchId)) {
            Document d = byStudent.get(s.getId());
            int total = d == null ? 0 : ((Number) d.get("total")).intValue();
            int attended = d == null ? 0 : ((Number) d.get("attended")).intValue();
            double pct = total == 0 ? 0.0 : Math.round(attended * 1000.0 / total) / 10.0;

            StudentAttendanceSummary sum = new StudentAttendanceSummary();
            sum.setStudentId(s.getId());
            sum.setStudentName(s.getName());
            sum.setTotalDays(total);
            sum.setAttendedDays(attended);
            sum.setPercentage(pct);
            sum.setAtRisk(total > 0 && pct < AT_RISK_THRESHOLD);
            out.add(sum);
        }
        out.sort(Comparator.comparingDouble(StudentAttendanceSummary::getPercentage));
        return out;
    }
}