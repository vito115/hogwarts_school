package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.service.FacultyService;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FacultyController.class)
public class FacultyControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FacultyService facultyService;

    @Test
    void createFaculty() throws Exception {
        Faculty gryffindor = new Faculty(1L, "Gryffindor", "Scarlet and Gold");

        when(facultyService.createFaculty(anyString(), anyString())).thenReturn(gryffindor);

        mockMvc.perform(post("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Gryffindor\",\"color\":\"Scarlet and Gold\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gryffindor"))
                .andExpect(jsonPath("$.color").value("Scarlet and Gold"));
    }

    @Test
    void getFaculty() throws Exception {
        Faculty slytherin = new Faculty(2L, "Slytherin", "Green and Silver");

        when(facultyService.getFacultyById(anyLong())).thenReturn(slytherin);

        mockMvc.perform(get("/faculty/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Slytherin"))
                .andExpect(jsonPath("$.color").value("Green and Silver"));
    }

    @Test
    void getAllFaculties() throws Exception {
        List<Faculty> faculties = Arrays.asList(
                new Faculty(1L, "Gryffindor", "Scarlet and Gold"),
                new Faculty(2L, "Slytherin", "Green and Silver"),
                new Faculty(3L, "Ravenclaw", "Blue and Bronze"),
                new Faculty(4L, "Hufflepuff", "Yellow and Black")
        );

        when(facultyService.getAllFaculties()).thenReturn(faculties);

        mockMvc.perform(get("/faculty"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].name").value("Gryffindor"))
                .andExpect(jsonPath("$[3].name").value("Hufflepuff"));
    }

    @Test
    void getFacultyByColor() throws Exception {
        List<Faculty> faculties = Arrays.asList(
                new Faculty(1L, "Gryffindor", "Scarlet and Gold"),
                new Faculty(5L, "Another Red Faculty", "Scarlet and Gold")
        );

        when(facultyService.getFacultyByColor(anyString())).thenReturn(faculties);

        mockMvc.perform(get("/faculty/color/Scarlet and Gold"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].color").value("Scarlet and Gold"))
                .andExpect(jsonPath("$[1].color").value("Scarlet and Gold"));
    }

    @Test
    void updateFaculty() throws Exception {
        Faculty updatedGryffindor = new Faculty(1L, "Gryffindor (updated)", "Red and Gold");

        when(facultyService.updateFaculty(anyLong(), anyString(), anyString()))
                .thenReturn(updatedGryffindor);

        mockMvc.perform(put("/faculty/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"name\":\"Gryffindor (updated)\",\"color\":\"Red and Gold\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gryffindor (updated)"))
                .andExpect(jsonPath("$.color").value("Red and Gold"));
    }

    @Test
    void deleteFaculty() throws Exception {
        Faculty deletedFaculty = new Faculty(1L, "Gryffindor", "Scarlet and Gold");

        when(facultyService.deleteFaculty(anyLong())).thenReturn(deletedFaculty);

        mockMvc.perform(delete("/faculty/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gryffindor"));
    }

    @Test
    void findByNameOrColorIgnoreCase() throws Exception {
        List<Faculty> faculties = Arrays.asList(
                new Faculty(1L, "Gryffindor", "Scarlet and Gold"),
                new Faculty(2L, "Slytherin", "Green and Silver")
        );

        when(facultyService.findByNameOrColorIgnoreCase(anyString(), anyString()))
                .thenReturn(faculties);

        mockMvc.perform(get("/faculty/search")
                        .param("name", "gryffindor")
                        .param("color", "green"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
