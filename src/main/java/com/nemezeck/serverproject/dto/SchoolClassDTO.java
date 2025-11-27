package com.nemezeck.serverproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SchoolClassDTO {
    private String code;
    private String name;
    private String classroom;
    private LocalTime startTime;
    private LocalTime endTime;
    private List<Integer> days;
    private String teacherCode;
    private String teacherName;
}
