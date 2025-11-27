package com.nemezeck.serverproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateClassRequest {
    private String code;
    private String name;
    private String classroom;
    private LocalTime startTime;
    private List<Integer> days;
    private String teacherCode;
}
