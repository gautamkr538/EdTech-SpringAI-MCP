package com.work.springmcp.domain.course.service;

import com.work.springmcp.domain.course.entity.Course;
import com.work.springmcp.domain.course.entity.CourseCategory;
import com.work.springmcp.domain.course.entity.CourseStatus;
import com.work.springmcp.domain.course.entity.DifficultyLevel;
import com.work.springmcp.domain.course.repository.CourseRepository;
import com.work.springmcp.exception.CourseNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(
                    id,
                    "I couldn't find the course you're looking for. " +
                    "Would you like to browse available courses?"
                ));
    }

    public List<Course> findAllActive() {
        return courseRepository.findByStatus(CourseStatus.ACTIVE);
    }

    public List<Course> findCourses(String category, String difficulty) {
        if (category != null && difficulty != null) {
            return courseRepository.findByCategoryAndDifficulty(
                CourseCategory.valueOf(category.toUpperCase()),
                DifficultyLevel.valueOf(difficulty.toUpperCase())
            );
        } else if (category != null) {
            return courseRepository.findByCategory(
                CourseCategory.valueOf(category.toUpperCase())
            );
        } else if (difficulty != null) {
            return courseRepository.findByDifficulty(
                DifficultyLevel.valueOf(difficulty.toUpperCase())
            );
        }
        return findAllActive();
    }

    public List<Course> searchByName(String name) {
        return courseRepository.findByNameContainingIgnoreCase(name);
    }

    public List<String> getAllCategories() {
        return courseRepository.findAll().stream()
                .map(c -> c.getCategory().name())
                .distinct()
                .collect(Collectors.toList());
    }
}
