package com.tarek.examora.repositories;

import com.tarek.examora.models.Course;
import com.tarek.examora.models.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    // 1. Live Available Exams: Current time is within the scheduling window
    @Query(value = "SELECT * FROM exams e WHERE e.course_id IN :courseIds " +
            "AND NOW() >= e.scheduled_time " +
            "AND NOW() <= DATE_ADD(e.scheduled_time, INTERVAL e.duration_minutes MINUTE) " +
            "AND e.id NOT IN (SELECT s.exam_id FROM submissions s WHERE s.student_id = :studentId)",
            nativeQuery = true)
    List<Exam> findAvailableExams(@Param("courseIds") List<Long> courseIds, @Param("studentId") Long studentId);

    // 2. Overdue/Missing Exams: The cutoff window has completely closed
    @Query(value = "SELECT * FROM exams e WHERE e.course_id IN :courseIds " +
            "AND NOW() > DATE_ADD(e.scheduled_time, INTERVAL e.duration_minutes MINUTE) " +
            "AND e.id NOT IN (SELECT s.exam_id FROM submissions s WHERE s.student_id = :studentId)",
            nativeQuery = true)
    List<Exam> findMissingExams(@Param("courseIds") List<Long> courseIds, @Param("studentId") Long studentId);
    List<Exam> findByCourseIn(Collection<Course> courses);
}