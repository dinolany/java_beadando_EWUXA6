package com.example.springmvcdemo.instructor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

public record InstructorDto(
        Long id,
        @NotBlank(message = "Instructor name is required")
        @Size(max = 80, message = "Instructor name must be at most 80 characters")
        String fullName,
        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        String email,
        @NotNull(message = "Experience years is required")
        @Min(value = 0, message = "Experience years must be non-negative")
        Integer experienceYears,
        @NotNull(message = "Salary is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be positive")
        Double salary,
        Long departmentId,
        Set<Long> courseIds
) {
    public Set<Long> safeCourseIds() {
        return courseIds == null ? new HashSet<>() : courseIds;
    }
}
