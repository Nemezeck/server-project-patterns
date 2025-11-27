package com.nemezeck.serverproject.service;


import com.nemezeck.serverproject.dto.ScheduleDTO;
import com.nemezeck.serverproject.dto.StudentDTO;
import com.nemezeck.serverproject.entity.SchoolClass;
import com.nemezeck.serverproject.entity.Student;
import com.nemezeck.serverproject.entity.StudentSchedule;
import com.nemezeck.serverproject.service.serviceimpl.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nemezeck.serverproject.repository.StudentRepository;
import com.nemezeck.serverproject.repository.StudentScheduleRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentScheduleRepository studentScheduleRepository;

    @Override
    @Transactional
    public StudentDTO createStudent(StudentDTO studentDTO) {
        if (studentRepository.existsById(studentDTO.getCode())) {
            throw new IllegalArgumentException("Student with code " + studentDTO.getCode() + " already exists");
        }

        Student student = new Student();
        student.setCode(studentDTO.getCode());
        student.setName(studentDTO.getName());
        student.setCurrentYear(studentDTO.getCurrentYear());

        Student saved = studentRepository.save(student);
        return mapToDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getStudentByCode(String code) {
        Student student = studentRepository.findById(code)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with code: " + code));
        return mapToDTO(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleDTO> getStudentSchedule(String studentCode) {
        if (!studentRepository.existsById(studentCode)) {
            throw new IllegalArgumentException("Student not found with code: " + studentCode);
        }

        List<StudentSchedule> schedules = studentScheduleRepository.findByStudentCode(studentCode);

        return schedules.stream()
                .map(this::mapToScheduleDTO)
                .collect(Collectors.toList());
    }

    private StudentDTO mapToDTO(Student student) {
        return new StudentDTO(
                student.getCode(),
                student.getName(),
                student.getCurrentYear()
        );
    }

    private ScheduleDTO mapToScheduleDTO(StudentSchedule schedule) {
        SchoolClass schoolClass = schedule.getSchoolClass();
        return new ScheduleDTO(
                schedule.getId(),
                schoolClass.getName(),
                schoolClass.getCode(),
                schoolClass.getClassroom(),
                schoolClass.getStartTime(),
                schoolClass.getEndTime(),
                schoolClass.getDays(),
                schoolClass.getTeacher() != null ? schoolClass.getTeacher().getName() : "Unassigned",
                schedule.getEnrollmentDate()
        );
    }
}
