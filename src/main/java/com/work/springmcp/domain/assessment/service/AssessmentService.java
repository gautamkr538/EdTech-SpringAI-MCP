package com.work.springmcp.domain.assessment.service;

import com.work.springmcp.domain.assessment.entity.Assessment;
import com.work.springmcp.domain.assessment.repository.AssessmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@Slf4j
public class AssessmentService {

    @Autowired
    private AssessmentRepository assessmentRepository;

    public List<Assessment> getAssessmentsByStudent(Long studentId) {
        return assessmentRepository.findByStudentId(studentId);
    }

    public List<Assessment> getAssessmentsByStudentAndCourse(Long studentId, Long courseId) {
        return assessmentRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    public Double getAverageScore(Long studentId) {
        Double avg = assessmentRepository.getAverageScore(studentId);
        return avg != null ? avg : 0.0;
    }

    public List<Assessment> getRecentAssessments(Long studentId) {
        return assessmentRepository.findRecentByStudentId(studentId);
    }
}