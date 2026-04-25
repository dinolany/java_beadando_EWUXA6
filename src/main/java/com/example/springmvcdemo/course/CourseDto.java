package com.example.springmvcdemo.course;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

public record CourseDto(
        Long id,
        @NotBlank(message = "Course code is required")
        @Size(max = 20, message = "Course code must be at most 20 characters")
        String code,
        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title must be at most 100 characters")
        String title,
        @NotNull(message = "Credit is required")
        @Min(value = 1, message = "Credit must be at least 1")
        Integer credit,
        @NotNull(message = "Max students is required")
        @Min(value = 1, message = "Max students must be at least 1")
        Integer maxStudents,
        Long instructorId,
        Set<Long> studentIds
) {
    public Set<Long> safeStudentIds() {
        return studentIds == null ? new HashSet<>() : studentIds;
    }
}
