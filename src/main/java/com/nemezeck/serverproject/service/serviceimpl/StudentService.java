package com.nemezeck.serverproject.service.serviceimpl;

import com.nemezeck.serverproject.dto.ScheduleDTO;
import com.nemezeck.serverproject.dto.StudentDTO;

import java.util.List;

public interface StudentService {

    StudentDTO createStudent(StudentDTO studentDTO);

    List<StudentDTO> getAllStudents();

    StudentDTO getStudentByCode(String code);

    List<ScheduleDTO> getStudentSchedule(String studentCode);


}
