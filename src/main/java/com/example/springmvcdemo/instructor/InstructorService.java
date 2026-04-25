package com.example.springmvcdemo.instructor;

import com.example.springmvcdemo.common.EntityNotFoundException;
import com.example.springmvcdemo.course.CourseRepository;
import com.example.springmvcdemo.department.Department;
import com.example.springmvcdemo.department.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InstructorService {

    private final InstructorRepository instructorRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public synchronized InstructorDto create(InstructorDto dto) {
        validateDepartment(dto.departmentId());
        validateCourseIds(dto.safeCourseIds());

        Instructor instructor = toModel(dto, null);
        Instructor saved = instructorRepository.save(instructor);

        if (saved.getDepartmentId() != null) {
            Department department = departmentRepository.findById(saved.getDepartmentId())
                    .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + saved.getDepartmentId()));
            if (!department.getInstructorIds().contains(saved.getId())) {
                department.getInstructorIds().add(saved.getId());
                departmentRepository.save(department);
            }
        }

        return toDto(saved);
    }

    public synchronized InstructorDto update(Long id, InstructorDto dto) {
        Instructor existing = instructorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Instructor not found with id: " + id));

        Long oldDepartmentId = existing.getDepartmentId();

        validateDepartment(dto.departmentId());
        validateCourseIds(dto.safeCourseIds());

        existing.setFullName(dto.fullName());
        existing.setEmail(dto.email());
        existing.setExperienceYears(dto.experienceYears());
        existing.setSalary(dto.salary());
        existing.setDepartmentId(dto.departmentId());
        existing.setCourseIds(new HashSet<>(dto.safeCourseIds()));

        Instructor saved = instructorRepository.save(existing);

        syncDepartmentMembership(saved.getId(), oldDepartmentId, saved.getDepartmentId());

        return toDto(saved);
    }

    public synchronized void delete(Long id) {
        Instructor existing = instructorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Instructor not found with id: " + id));

        instructorRepository.deleteById(id);
        syncDepartmentMembership(id, existing.getDepartmentId(), null);
    }

    public List<InstructorDto> list(Long departmentId) {
        return instructorRepository.findByDepartmentId(departmentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public InstructorDto getById(Long id) {
        return toDto(instructorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Instructor not found with id: " + id)));
    }

    private Instructor toModel(InstructorDto dto, Long existingId) {
        return Instructor.builder()
                .id(existingId)
                .fullName(dto.fullName())
                .email(dto.email())
                .experienceYears(dto.experienceYears())
                .salary(dto.salary())
                .departmentId(dto.departmentId())
                .courseIds(new HashSet<>(dto.safeCourseIds()))
                .build();
    }

    private void validateDepartment(Long departmentId) {
        if (departmentId != null) {
            departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + departmentId));
        }
    }

    private void validateCourseIds(Set<Long> courseIds) {
        for (Long courseId : courseIds) {
            courseRepository.findById(courseId)
                    .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + courseId));
        }
    }

    private void syncDepartmentMembership(Long instructorId, Long oldDepartmentId, Long newDepartmentId) {
        if (oldDepartmentId != null) {
            departmentRepository.findById(oldDepartmentId).ifPresent(dept -> {
                dept.getInstructorIds().remove(instructorId);
                departmentRepository.save(dept);
            });
        }
        if (newDepartmentId != null) {
            Department newDept = departmentRepository.findById(newDepartmentId)
                    .orElseThrow(() -> new EntityNotFoundException("Department not found with id: " + newDepartmentId));
            if (!newDept.getInstructorIds().contains(instructorId)) {
                newDept.getInstructorIds().add(instructorId);
                departmentRepository.save(newDept);
            }
        }
    }

    private InstructorDto toDto(Instructor instructor) {
        return new InstructorDto(
                instructor.getId(),
                instructor.getFullName(),
                instructor.getEmail(),
                instructor.getExperienceYears(),
                instructor.getSalary(),
                instructor.getDepartmentId(),
                new HashSet<>(instructor.getCourseIds())
        );
    }
}
