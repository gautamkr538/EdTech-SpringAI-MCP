package com.work.springmcp.domain.assessment.repository;

import com.work.springmcp.domain.assessment.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    List<Assessment> findByStudentId(Long studentId);

    List<Assessment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT AVG(a.score) FROM Assessment a WHERE a.student.id = :studentId")
    Double getAverageScore(@Param("studentId") Long studentId);

    @Query("SELECT a FROM Assessment a WHERE a.student.id = :studentId ORDER BY a.completedAt DESC")
    List<Assessment> findRecentByStudentId(@Param("studentId") Long studentId);
}
