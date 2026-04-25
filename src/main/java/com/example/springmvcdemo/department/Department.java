package com.example.springmvcdemo.department;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Department {

    private Long id;

    @NotBlank(message = "Department name is required")
    @Size(max = 80, message = "Department name must be at most 80 characters")
    private String name;

    @NotBlank(message = "Building is required")
    @Size(max = 80, message = "Building must be at most 80 characters")
    private String building;

    @NotNull(message = "Established year is required")
    @Min(value = 1900, message = "Established year must be 1900 or later")
    private Integer establishedYear;

    @NotNull(message = "Active flag is required")
    private Boolean active;

    @Builder.Default
    private List<Long> instructorIds = new ArrayList<>();
}
