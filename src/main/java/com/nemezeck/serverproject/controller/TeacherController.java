package com.nemezeck.serverproject.controller;

import com.nemezeck.serverproject.dto.SchoolClassDTO;
import com.nemezeck.serverproject.dto.TeacherDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.nemezeck.serverproject.service.TeacherServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherServiceImpl teacherService;

    @PostMapping
    public ResponseEntity<TeacherDTO> createTeacher(@RequestBody TeacherDTO teacherDTO) {
        TeacherDTO created = teacherService.createTeacher(teacherDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<TeacherDTO>> getAllTeachers() {
        List<TeacherDTO> teachers = teacherService.getAllTeachers();
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/{code}")
    public ResponseEntity<TeacherDTO> getTeacherByCode(@PathVariable String code) {
        TeacherDTO teacher = teacherService.getTeacherByCode(code);
        return ResponseEntity.ok(teacher);
    }

    @GetMapping("/{code}/schedule")
    public ResponseEntity<List<SchoolClassDTO>> getTeacherSchedule(@PathVariable String code) {
        List<SchoolClassDTO> schedule = teacherService.getTeacherSchedule(code);
        return ResponseEntity.ok(schedule);
    }
}
