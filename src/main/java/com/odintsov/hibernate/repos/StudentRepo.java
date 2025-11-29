package com.odintsov.hibernate.repos;

import com.odintsov.hibernate.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StudentRepo extends JpaRepository<Student, Long> {
    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.title = :courseName")
    List<Student> findStudentsByCourseName(String courseName);
}
