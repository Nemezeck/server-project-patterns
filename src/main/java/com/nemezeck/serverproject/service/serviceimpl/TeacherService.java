package com.nemezeck.serverproject.service.serviceimpl;

import com.nemezeck.serverproject.dto.SchoolClassDTO;
import com.nemezeck.serverproject.dto.TeacherDTO;

import java.util.List;

public interface TeacherService {
    TeacherDTO createTeacher(TeacherDTO teacherDTO);

    List<TeacherDTO> getAllTeachers();

    TeacherDTO getTeacherByCode(String code);

    List<SchoolClassDTO> getTeacherSchedule(String teacherCode);


}
