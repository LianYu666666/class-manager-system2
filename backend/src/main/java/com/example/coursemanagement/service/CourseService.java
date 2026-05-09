package com.example.coursemanagement.service;

import com.example.coursemanagement.dto.CourseDTO;
import com.example.coursemanagement.entity.Course;

import java.util.List;

public interface CourseService {
    List<Course> getAllCourses();
    Course getCourseById(Long id);
    Course createCourse(CourseDTO courseDTO);
    Course updateCourse(Long id, CourseDTO courseDTO);
    void deleteCourse(Long id);
    List<Course> getRecommendedCourses();
    List<Course> searchCourses(String keyword);
}