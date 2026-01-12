package ru.hogwarts.school.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.hogwarts.school.model.Student;

import java.util.Collection;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Collection<Student> findByAge(int age);

    Collection<Student> findByAgeBetween(int minAge, int maxAge);

    @Query("select count(s) from Student s")
    Integer getTotalCount();

    @Query("select avg(s.age) from Student s")
    Double getAverageAge();

    @Query(value = "select s from Student s order by s.id desc limit 5", nativeQuery = true)
    List<Student> getLastFiveStudents();
}
