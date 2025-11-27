package com.nemezeck.serverproject.service;

import com.nemezeck.serverproject.dto.SchoolClassDTO;
import com.nemezeck.serverproject.dto.TeacherDTO;
import com.nemezeck.serverproject.entity.SchoolClass;
import com.nemezeck.serverproject.entity.Teacher;
import com.nemezeck.serverproject.service.serviceimpl.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nemezeck.serverproject.repository.SchoolClassRepository;
import com.nemezeck.serverproject.repository.TeacherRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final SchoolClassRepository schoolClassRepository;

    @Override
    @Transactional
    public TeacherDTO createTeacher(TeacherDTO teacherDTO) {
        if (teacherRepository.existsById(teacherDTO.getCode())) {
            throw new IllegalArgumentException("Teacher with code " + teacherDTO.getCode() + " already exists");
        }

        Teacher teacher = new Teacher();
        teacher.setCode(teacherDTO.getCode());
        teacher.setName(teacherDTO.getName());

        Teacher saved = teacherRepository.save(teacher);
        return mapToDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherDTO> getAllTeachers() {
        return teacherRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherDTO getTeacherByCode(String code) {
        Teacher teacher = teacherRepository.findById(code)
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found with code: " + code));
        return mapToDTO(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SchoolClassDTO> getTeacherSchedule(String teacherCode) {
        if (!teacherRepository.existsById(teacherCode)) {
            throw new IllegalArgumentException("Teacher not found with code: " + teacherCode);
        }

        List<SchoolClass> classes = schoolClassRepository.findByTeacherCode(teacherCode);

        return classes.stream()
                .map(this::mapToClassDTO)
                .collect(Collectors.toList());
    }

    private TeacherDTO mapToDTO(Teacher teacher) {
        return new TeacherDTO(
                teacher.getCode(),
                teacher.getName()
        );
    }

    private SchoolClassDTO mapToClassDTO(SchoolClass schoolClass) {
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
