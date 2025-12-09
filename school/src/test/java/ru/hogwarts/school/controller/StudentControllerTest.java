package ru.hogwarts.school.controller;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class StudentControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    private Student testStudent;
    private String baseUrl;

    private static Student createStudent(String name, int age) {
        Student student = new Student();
        student.setName(name);
        student.setAge(age);
        return student;
    }

    private static Student createStudent(Long id, String name, int age) {
        Student student = createStudent(name, age);
        student.setId(id);
        return student;
    }

    @BeforeEach
    public void setUp() {
        baseUrl = "http://localhost:" + port + "/student";
        studentRepository.deleteAll();

        testStudent = createStudent("Harry Potter", 17);
        testStudent = studentRepository.save(testStudent);
    }

    @Test
    void createStudent() {
        Student newStudent = createStudent("Hermione Granger", 17);

        ResponseEntity<Student> response = restTemplate.postForEntity(
                baseUrl, newStudent, Student.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Hermione Granger", response.getBody().getName());
        assertEquals(17, response.getBody().getAge());
    }

    @Test
    void getStudent() {
        ResponseEntity<Student> response = restTemplate.getForEntity(
                baseUrl + "/" + testStudent.getId(), Student.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Harry Potter", response.getBody().getName());
    }

    @Test
    void getAllStudents() {
        studentRepository.save(createStudent("Ron Weasley", 17));
        studentRepository.save(createStudent("Draco Malfoy", 17));

        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl, Student[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 3);
    }

    @Test
    void getStudentsByAge() {
        studentRepository.save(createStudent("Ginny Weasley", 15));
        studentRepository.save(createStudent("Neville Longbottom", 17));

        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/age/17", Student[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        for (Student student : response.getBody()) {
            assertEquals(17, student.getAge());
        }
    }

    @Test
    void updateStudent() {
        Student updatedData = createStudent("Harry Potter (updated)", 18);
        restTemplate.put(baseUrl + "/" + testStudent.getId(), updatedData);

        Student updatedStudent = studentRepository.findById(testStudent.getId()).orElse(null);
        assertNotNull(updatedStudent);
        assertEquals("Harry Potter (updated)", updatedStudent.getName());
        assertEquals(18, updatedStudent.getAge());
    }

    @Test
    void deleteStudent() {
        restTemplate.delete(baseUrl + "/" + testStudent.getId());

        ResponseEntity<Student> response = restTemplate.getForEntity(
                baseUrl + "/" + testStudent.getId(), Student.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(studentRepository.existsById(testStudent.getId()));
    }

    @Test
    void findByAgeBetween() {
        studentRepository.save(createStudent("Luna Lovegood", 16));
        studentRepository.save(createStudent("Cedric Diggory", 18));
        studentRepository.save(createStudent("Cho Chang", 19));

        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/age-between?min=17&max=18", Student[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        for (Student student : response.getBody()) {
            assertTrue(student.getAge() >= 17 && student.getAge() <=18);
        }
    }
}
