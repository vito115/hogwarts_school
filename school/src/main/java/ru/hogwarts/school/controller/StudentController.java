package ru.hogwarts.school.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@RequestMapping("student")
@RestController
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/names/starting-with-a")
    public List<String> getStudentsNamesStartingWithA() {
        return studentService.getStudentsNamesStartingWithAUppercase();
    }

    @GetMapping("/average-simple")
    public Double getAverageAgeSimple() {
        return studentService.getAverageAgeSimple();
    }

    @GetMapping("/stream-parallel")
    public long getParallelStreamSum() {
        return java.util.stream.LongStream.rangeClosed(1, 1_000_000L)
                .parallel()
                .sum();
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student createdStudent = studentService.createStudent(student.getName(), student.getAge());
        return ResponseEntity.ok(createdStudent);
    }

    @GetMapping("{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(student);
    }

    @GetMapping
    public ResponseEntity<Collection<Student>> getAllStudents() {
        Collection<Student> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/age/{age}")
    public ResponseEntity<Collection<Student>> getStudentsByAge(@PathVariable int age) {
        Collection<Student> students = studentService.getStudentsByAge(age);
        return ResponseEntity.ok(students);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        Student updatedStudent = studentService.updateStudent(id, student.getName(), student.getAge());
        if (updatedStudent == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Student> deleteStudent(@PathVariable Long id) {
        Student deletedStudent = studentService.deleteStudent(id);
        if (deletedStudent == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(deletedStudent);
    }

    @GetMapping("/age-between")
    public Collection<Student> findByAgeBetween(
            @RequestParam int min,
            @RequestParam int max){
        return studentService.findByAgeBetween(min, max);
    }

    @GetMapping("/count")
    public ResponseEntity<Integer> getTotalCount() {
        Integer count = studentService.getTotalCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/average-age")
    public ResponseEntity<Double> getAverageAge() {
        Double averageAge = studentService.getAverageAge();
        return ResponseEntity.ok(averageAge);
    }

    @GetMapping("/last-five")
    public ResponseEntity<List<Student>> getLastFiveStudents() {
        List<Student> students = studentService.getLastFiveStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/print-parallel")
    public ResponseEntity<String> printParallel() {
        List<String> names = studentService.getAllStudents().stream()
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

        return ResponseEntity.ok("Запущен параллельный вывод");
    }

    @GetMapping("/print-synchronized")
    public ResponseEntity<String> printSynchronized() {
        List<String> names = studentService.getAllStudents().stream()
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

        return ResponseEntity.ok("Запущен синхроннизированный вывод");
    }
}
