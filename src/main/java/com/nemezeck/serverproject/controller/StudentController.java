package com.nemezeck.serverproject.controller;

import com.nemezeck.serverproject.dto.ScheduleDTO;
import com.nemezeck.serverproject.dto.StudentDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.nemezeck.serverproject.service.StudentServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentServiceImpl studentService;

    @PostMapping
    public ResponseEntity<StudentDTO> createStudent(@RequestBody StudentDTO studentDTO) {
        StudentDTO created = studentService.createStudent(studentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<StudentDTO>> getAllStudents() {
        List<StudentDTO> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{code}")
    public ResponseEntity<StudentDTO> getStudentByCode(@PathVariable String code) {
        StudentDTO student = studentService.getStudentByCode(code);
        return ResponseEntity.ok(student);
    }

    @GetMapping("/{code}/schedule")
    public ResponseEntity<List<ScheduleDTO>> getStudentSchedule(@PathVariable String code) {
        List<ScheduleDTO> schedule = studentService.getStudentSchedule(code);
        return ResponseEntity.ok(schedule);
    }
}
