package com.nemezeck.serverproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollStudentRequest {
    private String studentCode;
    private String classCode;
}
