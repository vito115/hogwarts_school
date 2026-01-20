package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    Logger logger = LoggerFactory.getLogger(StudentService.class);

    @Autowired
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
        logger.info("StudentService initialized with StudentRepository");
    }

    public Student createStudent(String name, int age) {
        logger.debug("Attempting to create student with name: {} and age: {}", name, age);
        try {
        Student student = new Student();
        student.setName(name);
        student.setAge(age);
        Student savedStudent = studentRepository.save(student);
        logger.info("Student created successfully with ID: {}, name: {}, age: {}",
                savedStudent.getId(), name, age);
        return savedStudent;
    } catch (Exception e) {
            logger.error("Failed to create student with name: {} and age: {}", name, age, e);
            throw e;
        }
        }

    public Student getStudentById(Long id) {
        logger.debug("Fetching student by ID: {}", id);
        try {
            Optional<Student> student = studentRepository.findById(id);
            if (student.isPresent()) {
                logger.info("Student found with ID: {}", id);
                return student.get();
            } else {
                logger.warn("Student not found with ID: {}", id);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error fetching student with ID: {}", id, e);
            throw e;
        }
    }

    public Student updateStudent(Long id, String name, int age) {
        logger.debug("Attempting to update student with ID: {}, name: {}, age{}", id, name, age);
        try {
            Optional<Student> existingStudent = studentRepository.findById(id);
            if (existingStudent.isPresent()) {
                Student student = existingStudent.get();
                String oldName = student.getName();
                int oldAge = student.getAge();
                student.setName(name);
                student.setAge(age);
                Student updatedStudent = studentRepository.save(student);
                logger.info("Student updated successfully with ID: {}, old name: {}, new name: {}, " +
                        "old age: {}, new age: {}", id, oldName, name, oldAge, age);
                return updatedStudent;
            } else {
                logger.warn("Cannot update student - student not found with ID: {}", id);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error updating student with ID: {}", id);
            throw e;
        }
    }

    public Student deleteStudent(Long id) {
        logger.debug("Attempting to delete student with ID: {}", id);
        try {
            Optional<Student> student = studentRepository.findById(id);
            if (student.isPresent()) {
                Student studentToDelete = student.get();
                studentRepository.deleteById(id);
                logger.info("Student deleted successfully with ID: {}, name: {}, age: {}",
                        id, studentToDelete.getName(), studentToDelete.getAge());
                return studentToDelete;
            } else {
                logger.warn("Cannot delete student - student not found with ID: {}", id);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error deleting student with ID: {}", id);
            throw e;
        }
    }

    public Collection<Student> getAllStudents() {
        logger.debug("Fetching all students");
        try {
            Collection<Student> students = studentRepository.findAll();
            logger.info("Retrieved {} students from database", students.size());
            return students;
        } catch (Exception e) {
            logger.error("Error fetching all students", e);
            throw e;
        }
    }

    public Collection<Student> findAll() {
        logger.debug("Fetching all students using findAll() method");
        try {
            Collection<Student> students = studentRepository.findAll();
            logger.info("Retrieved {} students using findAll()", students.size());
            return students;
        } catch (Exception e) {
            logger.error("Error in findAll() method", e);
            throw e;
        }
    }

    public List<String> getStudentsNamesStartingWithAUppercase() {
        logger.debug("Fetching students names starting with 'A'");
        try {
            Collection<Student> allStudents = findAll();

            List<String> result = allStudents.stream()
                    .filter(student -> {
                        if (student.getName() == null || student.getName().trim().isEmpty()) {

                            return false;
                        }

                        String upperName = student.getName().toUpperCase();
                        return upperName.startsWith("A") || upperName.startsWith("А");
                    })
                    .map(student -> student.getName().toUpperCase())
                    .sorted()
                    .distinct()
                    .collect(Collectors.toList());

            logger.info("Found {} student names starting with 'A/A': {}",
                    result.size(), result);
            return result;
        } catch (Exception e) {
            logger.error("Error fetching student names starting with 'A'", e);
            throw e;
        }
    }

    public Double getAverageAgeSimple() {
        Collection<Student> students = findAll();

        if (students.isEmpty()) {
            return 0.0;
        }

        return students.stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);
    }

    public Collection<Student> getStudentsByAge(int age) {
        logger.debug("Fetching students by age: {}", age);
        try {
            Collection<Student> students = studentRepository.findByAge(age);
            logger.info("Found {} students with age: {}", students.size(), age);
            return students;
        } catch (Exception e) {
            logger.error("Error fetching students by age: {}", age, e);
            throw e;
        }
    }

    public Collection<Student> findByAgeBetween(int minAge, int maxAge) {
        logger.debug("Fetching students with age between {} and {}", minAge, maxAge);
        try {
            Collection<Student> students = studentRepository.findByAgeBetween(minAge, maxAge);
            logger.info("Found {} students with age between {} and {}",
                    students.size(), minAge, maxAge);
            return students;
        } catch (Exception e) {
            logger.error("Error fetching by age between {} and {}", minAge, maxAge, e);
            throw e;
        }
    }

    public Integer getTotalCount() {
        logger.debug("Fetching total count of students");
        try {
            Integer count = studentRepository.getTotalCount();
            logger.info("Total student count: {}", count);
            return count;
        } catch (Exception e) {
            logger.error("Error fetching total student count", e);
            throw e;
        }
    }

    public Double getAverageAge() {
        logger.debug("Calculating average age of students");
        try {
            Double averageAge = studentRepository.getAverageAge();
            logger.info("Average age of students: {}", averageAge);
            return averageAge;
        } catch (Exception e) {
            logger.error("Error calculating average age of students", e);
            throw e;
        }
    }

    public List<Student> getLastFiveStudents() {
        logger.debug("Fetching last five students");
        try {
            List<Student> students = studentRepository.getLastFiveStudents();
            logger.info("Retrieved {} last students", students.size());
            return students;
        } catch (Exception e) {
            logger.error("Error fetching last five students", e);
            throw e;
        }
    }

    public void printStudentsInParallel() {
        List<String> names = getAllStudents().stream()
                .map(Student::getName)
                .limit(6)
                .collect(Collectors.toList());

        while (names.size() < 6) {
            names.add("Student " + (names.size() + 1));
        }

        System.out.println("Параллельный вывод:");

        System.out.println("Основной: " + names.get(0));
        System.out.println("Основной: " + names.get(1));

        new Thread(() -> {
            System.out.println("Поток_1: " + names.get(2));
            System.out.println("Поток_1: " + names.get(3));
        }).start();

        new Thread(() -> {
            System.out.println("Поток_2: " + names.get(4));
            System.out.println("Поток_2: " + names.get(5));
        }).start();
    }

    public void printStudentsSynchronized() {
        List<String> names = getAllStudents().stream()
                .map(Student::getName)
                .limit(6)
                .collect(Collectors.toList());

        while (names.size() < 6) {
            names.add("Student " + (names.size() + 1));
        }

        System.out.println("Синхронизированный вывод:");

        Object lock = new Object();

        synchronized (lock) {
            System.out.println("Основной: " + names.get(1));
            System.out.println("Основной: " + names.get(0));
        }

        new Thread(() -> {
            synchronized (lock) {
                System.out.println("Поток_1: " + names.get(2));
                System.out.println("Поток_1: " + names.get(3));
            }
        }).start();

        new Thread(() -> {
            synchronized (lock) {
                System.out.println("Поток_2: " + names.get(4));
                System.out.println("Поток_2: " + names.get(5));
            }
        }).start();
    }
}
