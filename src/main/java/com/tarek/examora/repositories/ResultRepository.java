package com.tarek.examora.repositories;

import com.tarek.examora.models.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByStudentId(Long studentId);
    List<Result> findByExamCourseId(Long courseId);
    Optional<Result> findByStudentIdAndExamId(Long studentId, Long examId);
    @Query("SELECT r FROM Result r WHERE r.marksObtained IS NULL AND r.exam.course.id IN :courseIds")
    List<Result> findPendingGradingByCourseIds(@Param("courseIds") List<Long> courseIds);

}