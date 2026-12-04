package com.eei6369lab.studentmanageement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class StudentControllerTest {

    private StudentRepository repository;
    private StudentController controller;

    @BeforeEach
    void setUp() {
        repository = mock(StudentRepository.class);
        controller = new StudentController(repository);
    }

    // TEST 1: Create a student
    @Test
    void createStudentTest() {

        StudentRequest request = new StudentRequest(
                "Kamal",
                "kamal@example.com",
                "Cloud Computing"
        );

        Student savedStudent = new Student();
        savedStudent.setId(1L);
        savedStudent.setName("Kamal");
        savedStudent.setEmail("kamal@example.com");
        savedStudent.setCourse("Cloud Computing");

        when(repository.save(any(Student.class)))
                .thenReturn(savedStudent);

        ResponseEntity<Student> response =
                controller.createStudent(request);

        assertEquals(HttpStatus.CREATED,
                response.getStatusCode());

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());

        assertEquals("Kamal",
                response.getBody().getName());

        verify(repository).save(any(Student.class));
    }

    // TEST 2: Read all students
    @Test
    void getAllStudentsTest() {

        Student student1 = new Student();
        student1.setId(1L);

        Student student2 = new Student();
        student2.setId(2L);

        when(repository.findAll())
                .thenReturn(List.of(student1, student2));

        List<Student> result =
                controller.getAllStudents();

        assertEquals(2, result.size());

        verify(repository).findAll();
    }

    // TEST 3: Read existing student
    @Test
    void getStudentFoundTest() {

        Student student = new Student();
        student.setId(1L);
        student.setName("Kamal");

        when(repository.findById(1L))
                .thenReturn(Optional.of(student));

        ResponseEntity<Student> response =
                controller.getStudent(1L);

        assertEquals(HttpStatus.OK,
                response.getStatusCode());

        assertNotNull(response.getBody());
        assertEquals("Kamal",
                response.getBody().getName());
    }

    // TEST 4: Read missing student
    @Test
    void getStudentNotFoundTest() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseEntity<Student> response =
                controller.getStudent(99L);

        assertEquals(HttpStatus.NOT_FOUND,
                response.getStatusCode());
    }

    // TEST 5: Update existing student
    @Test
    void updateStudentTest() {

        Student existing = new Student();
        existing.setId(1L);
        existing.setName("Kamal");
        existing.setEmail("old@example.com");
        existing.setCourse("Cloud Computing");

        StudentRequest request = new StudentRequest(
                "Updated Kamal",
                "updated@example.com",
                "Advanced Cloud Computing"
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing))
                .thenReturn(existing);

        ResponseEntity<Student> response =
                controller.updateStudent(1L, request);

        assertEquals(HttpStatus.OK,
                response.getStatusCode());

        assertEquals("Updated Kamal",
                existing.getName());

        assertEquals("updated@example.com",
                existing.getEmail());

        assertEquals("Advanced Cloud Computing",
                existing.getCourse());

        verify(repository).save(existing);
    }

    // TEST 6: Update missing student
    @Test
    void updateStudentNotFoundTest() {

        StudentRequest request = new StudentRequest(
                "Test Student",
                "test@example.com",
                "Cloud Computing"
        );

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseEntity<Student> response =
                controller.updateStudent(99L, request);

        assertEquals(HttpStatus.NOT_FOUND,
                response.getStatusCode());

        verify(repository, never())
                .save(any(Student.class));
    }

    // TEST 7: Delete existing student
    @Test
    void deleteStudentTest() {

        when(repository.existsById(1L))
                .thenReturn(true);

        ResponseEntity<Void> response =
                controller.deleteStudent(1L);

        assertEquals(HttpStatus.NO_CONTENT,
                response.getStatusCode());

        verify(repository).deleteById(1L);
    }

    // TEST 8: Delete missing student
    @Test
    void deleteStudentNotFoundTest() {

        when(repository.existsById(99L))
                .thenReturn(false);

        ResponseEntity<Void> response =
                controller.deleteStudent(99L);

        assertEquals(HttpStatus.NOT_FOUND,
                response.getStatusCode());

        verify(repository, never())
                .deleteById(anyLong());
    }
}
