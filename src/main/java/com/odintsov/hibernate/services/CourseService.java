package com.odintsov.hibernate.services;

import com.odintsov.hibernate.entities.Course;
import com.odintsov.hibernate.entities.Student;
import com.odintsov.hibernate.repos.CourseRepo;
import com.odintsov.hibernate.repos.StudentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final StudentRepo studentRepo;
    private final CourseRepo courseRepo;

    @Transactional
    public void addStudentToCourse(Long studentId, Long courseId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Студента з ID " + studentId + " не знайдено"));

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Курс з ID " + courseId + " не знайдено"));

        if (student.getCourses().contains(course)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Студент вже записаний на цей курс");
        }

        student.addCourse(course);  // двосторонній зв’язок
        studentRepo.save(student);  // cascade зробить все інше
    }

    @Transactional
    public void removeStudentFromCourse(Long studentId, Long courseId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Студента не знайдено"));

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Курс не знайдено"));

        if (!student.getCourses().contains(course)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Студент не записаний на цей курс");
        }

        student.removeCourse(course);
        studentRepo.save(student);
    }

    @Transactional
    public Course createCourse(String title, String description) {
        if (title == null || title.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Назва курсу обов'язкова");
        }

        Course course = new Course();
        course.setTitle(title.trim());

        return courseRepo.save(course);
    }

    public java.util.Set<Course> getStudentCourses(Long studentId) {
        return studentRepo.findById(studentId)
                .map(Student::getCourses)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Студента не знайдено"));
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        if (!courseRepo.existsById(courseId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Курс з ID " + courseId + " не знайдено");
        }
        courseRepo.deleteById(courseId);
    }
}