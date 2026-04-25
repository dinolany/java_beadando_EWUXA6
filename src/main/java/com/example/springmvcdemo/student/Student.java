package com.example.springmvcdemo.student;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    private Long id;

    @NotBlank(message = "Neptun code is required")
    @Pattern(regexp = "[A-Z0-9]{6}", message = "Neptun code must be 6 uppercase alphanumeric characters")
    private String neptunCode;

    @NotBlank(message = "Student name is required")
    @Size(max = 80, message = "Student name must be at most 80 characters")
    private String fullName;

    @NotNull(message = "Semester is required")
    @Min(value = 1, message = "Semester must be at least 1")
    private Integer semester;

    @NotNull(message = "GPA is required")
    @DecimalMin(value = "1.0", message = "GPA must be at least 1.0")
    @DecimalMax(value = "5.0", message = "GPA must be at most 5.0")
    private Double gpa;

    @NotNull(message = "Scholarship flag is required")
    private Boolean scholarship;

    @Builder.Default
    private Set<Long> courseIds = new HashSet<>();
}
