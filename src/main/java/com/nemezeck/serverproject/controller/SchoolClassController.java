package com.nemezeck.serverproject.controller;

import com.nemezeck.serverproject.dto.CreateClassRequest;
import com.nemezeck.serverproject.dto.EnrollStudentRequest;
import com.nemezeck.serverproject.dto.SchoolClassDTO;
import com.nemezeck.serverproject.entity.SchoolClass;
import com.nemezeck.serverproject.service.SchoolClassFilterServiceImpl;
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
    private final SchoolClassFilterServiceImpl classFilterService;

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

    /**
     * GET /api/classes/unassigned
     * Returns all classes without an assigned teacher
     */
    @GetMapping("/unassigned")
    public ResponseEntity<List<SchoolClassDTO>> getUnassignedClasses() {
        List<SchoolClass> classes = classFilterService.findUnassignedClasses();
        return ResponseEntity.ok(classes.stream()
                .map(this::mapToDTO)
                .toList());
    }

    /**
     * GET /api/classes/morning
     * Returns classes between 8:00 AM and 12:00 PM
     */
    @GetMapping("/morning")
    public ResponseEntity<List<SchoolClassDTO>> getMorningClasses() {
        List<SchoolClass> classes = classFilterService.findMorningClasses();
        return ResponseEntity.ok(classes.stream()
                .map(this::mapToDTO)
                .toList());
    }

    /**
     * GET /api/classes/afternoon
     * Returns classes between 1:00 PM and 6:00 PM
     */
    @GetMapping("/afternoon")
    public ResponseEntity<List<SchoolClassDTO>> getAfternoonClasses() {
        List<SchoolClass> classes = classFilterService.findAfternoonClasses();
        return ResponseEntity.ok(classes.stream()
                .map(this::mapToDTO)
                .toList());
    }

    /**
     * GET /api/classes/mwf
     * Returns classes on Monday, Wednesday, or Friday
     */
    @GetMapping("/mwf")
    public ResponseEntity<List<SchoolClassDTO>> getMWFClasses() {
        List<SchoolClass> classes = classFilterService.findMWFClasses();
        return ResponseEntity.ok(classes.stream()
                .map(this::mapToDTO)
                .toList());
    }

    /**
     * GET /api/classes/tth
     * Returns classes on Tuesday or Thursday
     */
    @GetMapping("/tth")
    public ResponseEntity<List<SchoolClassDTO>> getTuesdayThursdayClasses() {
        List<SchoolClass> classes = classFilterService.findTuesdayThursdayClasses();
        return ResponseEntity.ok(classes.stream()
                .map(this::mapToDTO)
                .toList());
    }

    /**
     * GET /api/classes/assigned
     * Returns all classes with an assigned teacher
     */
    @GetMapping("/assigned")
    public ResponseEntity<List<SchoolClassDTO>> getAssignedClasses() {
        List<SchoolClass> classes = classFilterService.findAssignedClasses();
        return ResponseEntity.ok(classes.stream()
                .map(this::mapToDTO)
                .toList());
    }

    /**
     * GET /api/classes/morning-mwf-with-teachers
     * Complex example: Morning MWF classes with assigned teachers
     */
    @GetMapping("/morning-mwf-with-teachers")
    public ResponseEntity<List<SchoolClassDTO>> getMorningMWFWithTeachers() {
        List<SchoolClass> classes = classFilterService.findMorningMWFWithTeachers();
        return ResponseEntity.ok(classes.stream()
                .map(this::mapToDTO)
                .toList());
    }

    private SchoolClassDTO mapToDTO(SchoolClass schoolClass) {
        return new SchoolClassDTO(
                schoolClass.getCode(),
                schoolClass.getName(),
                schoolClass.getClassroom(),
                schoolClass.getStartTime(),
                schoolClass.getEndTime(),
                schoolClass.getDays(),
                schoolClass.getTeacher() != null ? schoolClass.getTeacher().getCode() : null,
                schoolClass.getTeacher() != null ? schoolClass.getTeacher().getName() : null
        );
    }
}