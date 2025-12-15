package ru.hogwarts.school.controller;

import jakarta.validation.constraints.Null;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class FacultyControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FacultyRepository facultyRepository;

    private String baseUrl;
    private Faculty testFaculty;

    private static Faculty createFaculty(String name, String color) {
        Faculty faculty = new Faculty();
        faculty.setName(name);
        faculty.setColor(color);
        return faculty;
    }

    private static Faculty createFaculty(Long id, String name, String color) {
        Faculty faculty = createFaculty(name, color);
        faculty.setId(id);
        return faculty;
    }

    @BeforeEach
    public void setUp() {
        baseUrl = "http://localhost:" + port + "/faculty";
        facultyRepository.deleteAll();

        testFaculty = createFaculty("Gryffindor", "Scarlet");
        testFaculty = facultyRepository.save(testFaculty);
    }

    @Test
    void createFaculty() {
        Faculty newFaculty = createFaculty("Slytherin", "Green");

        ResponseEntity<Faculty> response = restTemplate.postForEntity(
                baseUrl, newFaculty, Faculty.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Slytherin", response.getBody().getName());
        assertEquals("Green", response.getBody().getColor());
    }

    @Test
    void getFaculty() {
        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                baseUrl + "/" + testFaculty.getId(), Faculty.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Gryffindor", response.getBody().getName());
    }

    @Test
    void getAllFaculties() {
        facultyRepository.save(createFaculty("Ravenclaw", "Blue"));
        facultyRepository.save(createFaculty("Hufflepuff", "Yellow"));

        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(
                baseUrl, Faculty[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 3);
    }

    @Test
    void getFacultyByColor() {
        facultyRepository.save(createFaculty("Slytherin", "Green"));
        facultyRepository.save(createFaculty("Another Gryffindor", "Scarlet"));

        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(
                baseUrl + "/color/Scarlet", Faculty[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        for (Faculty faculty : response.getBody()) {
            assertEquals("Scarlet", faculty.getColor());
        }
    }

    @Test
    void updateFaculty() {
        Faculty updatedData = createFaculty(testFaculty.getId(), "Gryffindor (updated)", "Red");

        restTemplate.put(baseUrl + "/" + testFaculty.getId(), updatedData);

        Faculty updatedFaculty = facultyRepository.findById(testFaculty.getId()).orElse(null);

        assertNotNull(updatedFaculty);
        assertEquals("Gryffindor (updated)", updatedFaculty.getName());
        assertEquals("Red", updatedFaculty.getColor());
    }

    @Test
    void deleteFaculty() {
        restTemplate.delete(baseUrl + "/" + testFaculty.getId());

        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                baseUrl + "/" + testFaculty.getId(), Faculty.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(facultyRepository.existsById(testFaculty.getId()));
    }

    @Test
    void findByNameOrColorIgnoreCase() {
        facultyRepository.save(createFaculty("Ravenclaw", "Blue"));
        facultyRepository.save(createFaculty("Slytherin", "Green"));

        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(
                baseUrl + "/search?name=ravenclaw&color=green", Faculty[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().length >= 1);
    }
}
