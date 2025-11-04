package com.work.springmcp.domain.assessment.entity;

import com.work.springmcp.domain.course.entity.Course;
import com.work.springmcp.domain.student.entity.Student;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "assessments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    private String title;

    @Enumerated(EnumType.STRING)
    private AssessmentType type;

    private Integer totalQuestions;

    private Integer correctAnswers;

    private Double score; // Percentage

    @CreationTimestamp
    private LocalDateTime completedAt;

    @Column(length = 2000)
    private String feedback;
}