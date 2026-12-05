package com.edutrack.edutrack.repository;

import com.edutrack.edutrack.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StudentRepository extends MongoRepository<Student, String> {
    List<Student> findByBatchId(String batchId);
}