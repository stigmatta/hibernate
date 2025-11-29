package com.odintsov.hibernate.repos;

import com.odintsov.hibernate.entities.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepo extends JpaRepository<Course, Long> {
}
