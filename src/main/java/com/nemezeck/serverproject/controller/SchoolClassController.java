package com.nemezeck.serverproject.controller;

import com.nemezeck.serverproject.dto.CreateClassRequest;
import com.nemezeck.serverproject.dto.EnrollStudentRequest;
import com.nemezeck.serverproject.dto.SchoolClassDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.nemezeck.serverproject.service.SchoolClassServiceImpl;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class SchoolClassController {

    private final SchoolClassServiceImpl schoolClassService;

    @PostMapping
    public ResponseEntity<SchoolClassDTO> createClass(@RequestBody CreateClassRequest request) {
        SchoolClassDTO created = schoolClassService.createClass(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{classCode}/assign-teacher/{teacherCode}")
    public ResponseEntity<Void> assignTeacherToClass(
            @PathVariable String classCode,
            @PathVariable String teacherCode) {
        schoolClassService.assignTeacherToClass(classCode, teacherCode);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{classCode}/update-time")
    public ResponseEntity<SchoolClassDTO> updateClassTime(
            @PathVariable String classCode,
            @RequestParam String startTime) {
        LocalTime newStartTime = LocalTime.parse(startTime);
        SchoolClassDTO updated = schoolClassService.updateClassTime(classCode, newStartTime);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/enroll")
    public ResponseEntity<Void> enrollStudent(@RequestBody EnrollStudentRequest request) {
        schoolClassService.enrollStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/unenroll/{studentCode}/{classCode}")
    public ResponseEntity<Void> unenrollStudent(
            @PathVariable String studentCode,
            @PathVariable String classCode) {
        schoolClassService.unenrollStudent(studentCode, classCode);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<SchoolClassDTO>> getAllClasses() {
        List<SchoolClassDTO> classes = schoolClassService.getAllClasses();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/{code}")
    public ResponseEntity<SchoolClassDTO> getClassByCode(@PathVariable String code) {
        SchoolClassDTO schoolClass = schoolClassService.getClassByCode(code);
        return ResponseEntity.ok(schoolClass);
    }
}