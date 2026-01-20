package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Test
    void createStudent() throws Exception{
        Student harry = new Student(1L, "Harry Potter", 17);

        when(studentService.createStudent(anyString(), anyInt())).thenReturn(harry);

        mockMvc.perform(post("/student")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Harry Potter\",\"age\":17}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Harry Potter"))
                .andExpect(jsonPath("$.age").value(17));
    }

    @Test
    void getStudent() throws Exception {
        Student hermione = new Student(2L, "Hermione Granger", 17);

        when(studentService.getStudentById(anyLong())).thenReturn(hermione);

        mockMvc.perform(get("/student/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hermione Granger"))
                .andExpect(jsonPath("$.age").value(17));
    }

    @Test
    void getAllStudents() throws Exception {
        List<Student> students = Arrays.asList(
                new Student(1L, "Harry Potter", 17),
                new Student(2L, "Hermione Granger", 17),
                new Student(3L, "Ron Weasley", 17)
        );

        when(studentService.getAllStudents()).thenReturn(students);

        mockMvc.perform(get("/student"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Harry Potter"))
                .andExpect(jsonPath("$[1].name").value("Hermione Granger"))
                .andExpect(jsonPath("$[2].name").value("Ron Weasley"));
    }

    @Test
    void getStudentsByAge() throws Exception {
        List<Student> students = Arrays.asList(
                new Student(1L, "Harry Potter", 17),
                new Student(2L, "Hermione Granger", 17)
        );

        when(studentService.getStudentsByAge(anyInt())).thenReturn(students);

        mockMvc.perform(get("/student/age/17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].age").value(17))
                .andExpect(jsonPath("$[1].age").value(17));
    }

    @Test
    void updateStudent() throws Exception {
        Student updatedHarry = new Student(1L, "Harry Potter (updated)", 18);

        when(studentService.updateStudent(anyLong(), anyString(), anyInt()))
                .thenReturn(updatedHarry);

        mockMvc.perform(put("/student/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Harry Potter (updated)\",\"age\":18}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Harry Potter (updated)"))
                .andExpect(jsonPath("$.age").value(18));
    }

    @Test
    void deleteStudent() throws Exception {
        Student deletedStudent = new Student(1L, "Harry Potter", 17);

        when(studentService.deleteStudent(anyLong())).thenReturn(deletedStudent);

        mockMvc.perform(delete("/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Harry Potter"))
                .andExpect(jsonPath("$.age").value(17));
    }

    @Test
    void findByAgeBetween() throws Exception {
        List<Student> students = Arrays.asList(
                new Student(1L, "Harry Potter", 17),
                new Student(2L, "Hermione Granger", 18)
        );

        when(studentService.findByAgeBetween(anyInt(), anyInt())).thenReturn(students);

        mockMvc.perform(get("/student/age-between")
                        .param("min", "17")
                        .param("max", "18"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
