package com.odintsov.hibernate.controllers;

import com.odintsov.hibernate.entities.Course;
import com.odintsov.hibernate.entities.Student;
import com.odintsov.hibernate.repos.CourseRepo;
import com.odintsov.hibernate.services.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CourseRepo courseRepo;

    @PostMapping
    public ResponseEntity<String> saveCourse(
            @RequestParam(required = false, name = "_method") String _method,
            @RequestParam(required = false, name = "id") Long id,
            @RequestParam(name = "title") String title) {

        if (title == null || title.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Назва курсу обов'язкова");
        }

        Course newCourse = new Course();
        newCourse.setTitle(title.trim());
        Course saved = courseRepo.save(newCourse);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Курс створено: " + saved.getTitle() + " (ID: " + saved.getId() + ")");
    }

    @GetMapping
    public String courses() {
        return "courses";
    }

    @GetMapping("/all")
    @ResponseBody
    public List<Course> getAllCourses() {
        return courseRepo.findAll();
    }

    @GetMapping("/{id}")
    @ResponseBody
    public Course getCourse(@PathVariable Long id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Курс з ID " + id + " не знайдено"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok("Курс з ID " + id + " успішно видалено");
    }

    @GetMapping("/{id}/students")
    @ResponseBody
    public List<Student> getStudentsOnCourse(@PathVariable Long id) {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return new ArrayList<>(course.getStudents());
    }
}
