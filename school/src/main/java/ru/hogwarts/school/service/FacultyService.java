package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;
    Logger logger = LoggerFactory.getLogger(FacultyService.class);

    @Autowired
    public FacultyService(FacultyRepository facultyRepository) {
        this.facultyRepository = facultyRepository;
        logger.info("FacultyService initialized with FacultyRepository");
    }

    public Faculty createFaculty(String name, String color) {
        logger.debug("Attempting to create faculty with name: {} and color: {}",
                name, color);
        try {
            Faculty faculty = new Faculty();
            faculty.setName(name);
            faculty.setColor(color);
            Faculty savedFaculty = facultyRepository.save(faculty);
            logger.info("Faculty created successfully with ID: {}, name: {}, color: {}",
                    savedFaculty.getId(), name, color);
            return savedFaculty;
        } catch (Exception e) {
            logger.error("Failed to create faculty with name:{} and color:{}",
                    name, color, e);
            throw e;
        }
    }

    public Faculty getFacultyById(Long id) {
        logger.debug("Fetching faculty by ID:{}", id);
        try {
            Optional<Faculty> faculty = facultyRepository.findById(id);
            if (faculty.isPresent()) {
                Faculty foundFaculty = faculty.get();
                logger.info("Faculty found - ID:{}, name:{}, color:{}",
                        id, foundFaculty.getName(), foundFaculty.getColor());
                return foundFaculty;
            } else {
                logger.warn("Faculty not found with ID:{}", id);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error fetching faculty with ID:{}", id, e);
            throw e;
        }
    }

    public Faculty updateFaculty(Long id, String name, String color) {
        logger.debug("Attempting to update faculty with ID:{}, new name:{}, new color:{}",
                id, name,color);
        try {
            Optional<Faculty> existingFaculty = facultyRepository.findById(id);
            if (existingFaculty.isPresent()) {
                Faculty faculty = existingFaculty.get();
                String oldName = faculty.getName();
                String oldColor = faculty.getColor();
                faculty.setName(name);
                faculty.setColor(color);
                Faculty updatedFaculty = facultyRepository.save(faculty);
                logger.info("Faculty updated successfully with ID:{}, " +
                                "old name:{}, new name:{}, " +
                                "old color:{}, new color:{}",
                        id, oldName, name, oldColor, color);
                return updatedFaculty;
            } else {
                logger.warn("Cannot update faculty - faculty not found with ID:{}", id);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error updating faculty with ID:{}", id, e);
            throw e;
        }
    }

    public Faculty deleteFaculty(Long id) {
        logger.debug("Attempting to delete faculty with ID:{}", id);
        try {
            Optional<Faculty> faculty = facultyRepository.findById(id);
            if (faculty.isPresent()) {
                Faculty facultyToDelete = faculty.get();
                facultyRepository.deleteById(id);
                logger.info("Faculty deleted successfully with ID:{}, name:{}, color:{}",
                        id, facultyToDelete.getName(), facultyToDelete.getColor());
                return facultyToDelete;
            } else {
                logger.warn("Cannot delete faculty - faculty not found with ID:{}", id);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error deleting faculty with ID:{}", id, e);
            throw e;
        }
    }

    public Collection<Faculty> getAllFaculties() {
        logger.debug("Fetching all faculties");
        try {
            Collection<Faculty> faculties = facultyRepository.findAll();
            logger.info("Retrieved {} faculties from database", faculties.size());
            return faculties;
        } catch (Exception e) {
            logger.error("Error fetching all faculties", e);
            throw e;
        }
    }

    public Collection<Faculty> getFacultyByColor(String color) {
        logger.debug("Fetching faculties by color:{}", color);
        try {
            Collection<Faculty> faculties = facultyRepository.findByColorIgnoreCase(color);
            logger.info("Found {} faculties with color:{}",
                    faculties.size(), color);
            return faculties;
        } catch (Exception e) {
            logger.error("Error fetching faculties by color:{}", color, e);
            throw e;
        }
    }

    public Collection<Faculty> findByNameOrColorIgnoreCase(String name, String color) {
        logger.debug("Searching faculties by name:{} or color:{}", name, color);
        try {
            Collection<Faculty> faculties = facultyRepository.findByNameIgnoreCaseOrColorIgnoreCase(name, color);
            logger.info("Found {} faculties matching name:{} or color:{}",
                    faculties.size(), name, color);
            return faculties;
        } catch (Exception e) {
            logger.error("Error searching faculties by name:{} or color:{}",
                    name, color, e);
            throw e;
        }
    }

    public String getLongestFacultyName() {
        return facultyRepository.findAll().stream()
                .map(Faculty::getName)
                .filter(name -> name != null && !name.trim().isEmpty())
                .max(Comparator.comparingInt(String::length))
                .orElse("No faculties found");
    }
}

