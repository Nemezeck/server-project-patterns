package com.nemezeck.serverproject.service;

import com.nemezeck.serverproject.dto.CreateClassRequest;
import com.nemezeck.serverproject.dto.EnrollStudentRequest;
import com.nemezeck.serverproject.dto.SchoolClassDTO;
import com.nemezeck.serverproject.entity.SchoolClass;
import com.nemezeck.serverproject.entity.Student;
import com.nemezeck.serverproject.entity.StudentSchedule;
import com.nemezeck.serverproject.entity.Teacher;
import com.nemezeck.serverproject.service.serviceimpl.SchoolClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nemezeck.serverproject.repository.SchoolClassRepository;
import com.nemezeck.serverproject.repository.StudentRepository;
import com.nemezeck.serverproject.repository.StudentScheduleRepository;
import com.nemezeck.serverproject.repository.TeacherRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SchoolClassServiceImpl implements SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final StudentScheduleRepository studentScheduleRepository;

    @Override
    @Transactional
    public SchoolClassDTO createClass(CreateClassRequest request) {
        if (schoolClassRepository.existsById(request.getCode())) {
            throw new IllegalArgumentException("Class with code " + request.getCode() + " already exists");
        }

        // Validate days
        validateDays(request.getDays());

        // Teacher is optional
        Teacher teacher = null;
        if (request.getTeacherCode() != null && !request.getTeacherCode().isEmpty()) {
            teacher = teacherRepository.findById(request.getTeacherCode())
                    .orElseThrow(() -> new IllegalArgumentException("Teacher not found with code: " + request.getTeacherCode()));
        }

        // Calculate end time (start time + 2 hours)
        LocalTime endTime = request.getStartTime().plusHours(2);

        // Check for classroom conflicts (time overlap first)
        List<SchoolClass> potentialConflicts = schoolClassRepository.findConflictingClasses(
                request.getClassroom(),
                request.getStartTime(),
                endTime
        );

        // Filter by day overlap
        List<SchoolClass> conflicts = potentialConflicts.stream()
                .filter(existing -> hasDayOverlap(request.getDays(), existing.getDays()))
                .toList();

        if (!conflicts.isEmpty()) {
            SchoolClass conflict = conflicts.get(0);
            throw new IllegalArgumentException(
                    String.format("Classroom %s is already booked on %s from %s to %s by class %s",
                            request.getClassroom(),
                            formatDays(conflict.getDays()),
                            conflict.getStartTime(),
                            conflict.getEndTime(),
                            conflict.getName())
            );
        }

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode(request.getCode());
        schoolClass.setName(request.getName());
        schoolClass.setClassroom(request.getClassroom());
        schoolClass.setStartTime(request.getStartTime());
        schoolClass.setEndTime(endTime);
        schoolClass.setDays(request.getDays());
        schoolClass.setTeacher(teacher);

        SchoolClass saved = schoolClassRepository.save(schoolClass);
        return mapToDTO(saved);
    }

    @Override
    @Transactional
    public void assignTeacherToClass(String classCode, String teacherCode) {
        SchoolClass schoolClass = schoolClassRepository.findById(classCode)
                .orElseThrow(() -> new IllegalArgumentException("Class not found with code: " + classCode));

        Teacher teacher = teacherRepository.findById(teacherCode)
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found with code: " + teacherCode));

        schoolClass.setTeacher(teacher);
        schoolClassRepository.save(schoolClass);
    }
    @Override
    @Transactional
    public SchoolClassDTO updateClassTime(String classCode, LocalTime newStartTime) {
        SchoolClass schoolClass = schoolClassRepository.findById(classCode)
                .orElseThrow(() -> new IllegalArgumentException("Class not found with code: " + classCode));

        LocalTime newEndTime = newStartTime.plusHours(2);

        // Check for conflicts (excluding the current class)
        List<SchoolClass> potentialConflicts = schoolClassRepository.findConflictingClassesExcludingCurrent(
                schoolClass.getClassroom(),
                newStartTime,
                newEndTime,
                classCode
        );

        // Filter by day overlap
        List<SchoolClass> conflicts = potentialConflicts.stream()
                .filter(existing -> hasDayOverlap(schoolClass.getDays(), existing.getDays()))
                .toList();

        if (!conflicts.isEmpty()) {
            SchoolClass conflict = conflicts.get(0);
            throw new IllegalArgumentException(
                    String.format("Classroom %s is already booked on %s from %s to %s by class %s",
                            schoolClass.getClassroom(),
                            formatDays(conflict.getDays()),
                            conflict.getStartTime(),
                            conflict.getEndTime(),
                            conflict.getName())
            );
        }

        schoolClass.setStartTime(newStartTime);
        schoolClass.setEndTime(newEndTime);

        SchoolClass updated = schoolClassRepository.save(schoolClass);
        return mapToDTO(updated);
    }

    @Override
    @Transactional
    public void enrollStudent(EnrollStudentRequest request) {
        Student student = studentRepository.findById(request.getStudentCode())
                .orElseThrow(() -> new IllegalArgumentException("Student not found with code: " + request.getStudentCode()));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassCode())
                .orElseThrow(() -> new IllegalArgumentException("Class not found with code: " + request.getClassCode()));

        // Check if student is already enrolled in this class
        if (studentScheduleRepository.findByStudentCodeAndClassCode(request.getStudentCode(), request.getClassCode()).isPresent()) {
            throw new IllegalArgumentException("Student is already enrolled in this class");
        }
        // Check student's schedule for time + day conflicts
        if(student.getSchedules().stream().anyMatch(existingSchedule -> {
            SchoolClass existingClass = existingSchedule.getSchoolClass();

            // Check time overlap: (newStart < existingEnd AND newEnd > existingStart)
            boolean timeOverlap = schoolClass.getStartTime().isBefore(existingClass.getEndTime()) &&
                    schoolClass.getEndTime().isAfter(existingClass.getStartTime());

            // Check day overlap: any shared days
            boolean dayOverlap = schoolClass.getDays().stream()
                    .anyMatch(existingClass.getDays()::contains);

            return timeOverlap && dayOverlap;
        })) {
            throw new IllegalArgumentException("Student already has a class at this time");
        }
        StudentSchedule schedule = new StudentSchedule();
        schedule.setStudent(student);
        schedule.setSchoolClass(schoolClass);
        schedule.setEnrollmentDate(LocalDate.now());

        studentScheduleRepository.save(schedule);
    }

    @Override
    @Transactional
    public void unenrollStudent(String studentCode, String classCode) {
        StudentSchedule schedule = studentScheduleRepository.findByStudentCodeAndClassCode(studentCode, classCode)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found for student " + studentCode + " in class " + classCode));

        studentScheduleRepository.delete(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SchoolClassDTO> getAllClasses() {
        return schoolClassRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SchoolClassDTO getClassByCode(String code) {
        SchoolClass schoolClass = schoolClassRepository.findById(code)
                .orElseThrow(() -> new IllegalArgumentException("Class not found with code: " + code));
        return mapToDTO(schoolClass);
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

    private void validateDays(List<Integer> days) {
        if (days == null || days.isEmpty()) {
            throw new IllegalArgumentException("Class must have at least one day specified");
        }

        for (Integer day : days) {
            if (day < 1 || day > 5) {
                throw new IllegalArgumentException(
                        "Invalid day value: " + day + ". Days must be between 1 (Monday) and 5 (Friday)"
                );
            }
        }
    }

    private boolean hasDayOverlap(List<Integer> days1, List<Integer> days2) {
        if (days1 == null || days2 == null) {
            return false;
        }
        return days1.stream().anyMatch(days2::contains);
    }

    private String formatDays(List<Integer> days) {
        if (days == null || days.isEmpty()) {
            return "";
        }

        String[] dayNames = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        return days.stream()
                .sorted()
                .map(day -> dayNames[day - 1])
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }
}
