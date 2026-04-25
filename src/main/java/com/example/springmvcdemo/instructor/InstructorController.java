package com.example.springmvcdemo.instructor;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/instructors")
@RequiredArgsConstructor
public class InstructorController {

    private final InstructorService instructorService;

    @PostMapping
    public ResponseEntity<InstructorDto> create(@Valid @RequestBody InstructorDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(instructorService.create(dto));
    }

    @PutMapping("/{id}")
    public InstructorDto update(@PathVariable Long id, @Valid @RequestBody InstructorDto dto) {
        return instructorService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        instructorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<InstructorDto> list(@RequestParam(required = false) Long departmentId) {
        return instructorService.list(departmentId);
    }

    @GetMapping("/{id}")
    public InstructorDto getById(@PathVariable Long id) {
        return instructorService.getById(id);
    }
}