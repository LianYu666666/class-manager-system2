package com.example.coursemanagement.service.impl;

import com.example.coursemanagement.dto.CourseDTO;
import com.example.coursemanagement.entity.Course;
import com.example.coursemanagement.repository.CourseRepository;
import com.example.coursemanagement.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课程不存在，ID: " + id));
    }

    @Override
    public Course createCourse(CourseDTO courseDTO) {
        Course course = new Course();
        copyDtoToEntity(courseDTO, course);
        return courseRepository.save(course);
    }

    @Override
    public Course updateCourse(Long id, CourseDTO courseDTO) {
        Course course = getCourseById(id);
        copyDtoToEntity(courseDTO, course);
        return courseRepository.save(course);
    }

    @Override
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new RuntimeException("课程不存在，ID: " + id);
        }
        courseRepository.deleteById(id);
    }

    @Override
    public List<Course> getRecommendedCourses() {
        return courseRepository.findByIsRecommendedTrue();
    }

    @Override
    public List<Course> searchCourses(String keyword) {
        return courseRepository.findByNameContaining(keyword);
    }

    private void copyDtoToEntity(CourseDTO dto, Course entity) {
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setTeacher(dto.getTeacher());
        entity.setDuration(dto.getDuration());
        entity.setPrice(dto.getPrice());
        entity.setCoverImage(dto.getCoverImage());
        entity.setIsRecommended(dto.getIsRecommended());
    }
}