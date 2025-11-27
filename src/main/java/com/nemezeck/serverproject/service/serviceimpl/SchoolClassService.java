package com.nemezeck.serverproject.service.serviceimpl;

import com.nemezeck.serverproject.dto.CreateClassRequest;
import com.nemezeck.serverproject.dto.EnrollStudentRequest;
import com.nemezeck.serverproject.dto.SchoolClassDTO;

import java.time.LocalTime;
import java.util.List;

public interface SchoolClassService {
    SchoolClassDTO createClass(CreateClassRequest request);

    void assignTeacherToClass(String classCode, String teacherCode);

    SchoolClassDTO updateClassTime(String classCode, LocalTime newStartTime);

    void enrollStudent(EnrollStudentRequest request);

    void unenrollStudent(String studentCode, String classCode);

    List<SchoolClassDTO> getAllClasses();

    SchoolClassDTO getClassByCode(String code);
}
