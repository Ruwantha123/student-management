package com.eei6369lab.studentmanageement;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // CREATE: Add a new student using DTO
    @PostMapping
    public ResponseEntity<Student> createStudent(
            @RequestBody StudentRequest request) {

        Student student = new Student();
        student.setName(request.name());
        student.setEmail(request.email());
        student.setCourse(request.course());

        Student saved = repository.save(student);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved);
    }

    // READ: Get all students
    @GetMapping
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // READ: Get one student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // UPDATE: Update an existing student using DTO
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentRequest request) {

        return repository.findById(id).map(student -> {

            student.setName(request.name());
            student.setEmail(request.email());
            student.setCourse(request.course());

            Student updated = repository.save(student);

            return ResponseEntity.ok(updated);

        }).orElseGet(() ->
                ResponseEntity.notFound().build());
    }

    // DELETE: Remove a student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
