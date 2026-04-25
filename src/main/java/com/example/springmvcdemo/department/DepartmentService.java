package com.example.springmvcdemo.department;

import com.example.springmvcdemo.common.DomainValidationException;
import com.example.springmvcdemo.common.EntityNotFoundException;
import com.example.springmvcdemo.instructor.InstructorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final InstructorRepository instructorRepository;

    public synchronized DepartmentDto create(DepartmentDto dto) {
        Department department = toModel(dto, null);
        Department saved = departmentRepository.save(department);
        return toDto(saved);
    }

    public synchronized DepartmentDto update(Long id, DepartmentDto dto) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + id));

        existing.setName(dto.name());
        existing.setBuilding(dto.building());
        existing.setEstablishedYear(dto.establishedYear());
        existing.setActive(dto.active());
        existing.setInstructorIds(new ArrayList<>(dto.safeInstructorIds()));

        validateInstructorIds(existing.getInstructorIds());

        Department saved = departmentRepository.save(existing);
        return toDto(saved);
    }

    public synchronized void delete(Long id) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + id));

        if (!existing.getInstructorIds().isEmpty()) {
            throw new DomainValidationException("Department cannot be deleted while instructors are assigned");
        }

        departmentRepository.deleteById(id);
    }

    public List<DepartmentDto> list(String nameContains) {
        return departmentRepository.findByNameContains(nameContains)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public DepartmentDto getById(Long id) {
        return toDto(departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + id)));
    }

    private Department toModel(DepartmentDto dto, Long existingId) {
        Department department = Department.builder()
                .id(existingId)
                .name(dto.name())
                .building(dto.building())
                .establishedYear(dto.establishedYear())
                .active(dto.active())
                .instructorIds(new ArrayList<>(dto.safeInstructorIds()))
                .build();

        validateInstructorIds(department.getInstructorIds());
        return department;
    }

    private void validateInstructorIds(List<Long> instructorIds) {
        for (Long instructorId : instructorIds) {
            instructorRepository.findById(instructorId)
                    .orElseThrow(() -> new EntityNotFoundException("Instructor not found with id: " + instructorId));
        }
    }

    private DepartmentDto toDto(Department department) {
        return new DepartmentDto(
                department.getId(),
                department.getName(),
                department.getBuilding(),
                department.getEstablishedYear(),
                department.getActive(),
                new ArrayList<>(department.getInstructorIds())
        );
    }
}
