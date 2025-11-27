package com.nemezeck.serverproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleDTO {
    private Long scheduleId;
    private String className;
    private String classCode;
    private String classroom;
    private LocalTime startTime;
    private LocalTime endTime;
    private List<Integer> days;
    private String teacherName;
    private LocalDate enrollmentDate;
}
