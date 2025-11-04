package com.work.springmcp.domain.course.repository;

import com.work.springmcp.domain.course.entity.Course;
import com.work.springmcp.domain.course.entity.CourseCategory;
import com.work.springmcp.domain.course.entity.CourseStatus;
import com.work.springmcp.domain.course.entity.DifficultyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByStatus(CourseStatus status);

    List<Course> findByCategory(CourseCategory category);

    List<Course> findByDifficulty(DifficultyLevel difficulty);

    List<Course> findByCategoryAndDifficulty(CourseCategory category, DifficultyLevel difficulty);

    List<Course> findByNameContainingIgnoreCase(String name);
}
