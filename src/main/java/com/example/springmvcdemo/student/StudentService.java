package com.example.springmvcdemo.student;

import com.example.springmvcdemo.common.DomainValidationException;
import com.example.springmvcdemo.common.EntityNotFoundException;
import com.example.springmvcdemo.course.Course;
import com.example.springmvcdemo.course.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public synchronized StudentDto create(StudentDto dto) {
        validateCourseIds(dto.safeCourseIds(), null);

        Student student = toModel(dto, null);
        Student saved = studentRepository.save(student);

        syncCourseMembership(saved.getId(), Set.of(), saved.getCourseIds());

        return toDto(saved);
    }

    public synchronized StudentDto update(Long id, StudentDto dto) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));

        Set<Long> oldCourseIds = new HashSet<>(existing.getCourseIds());

        validateCourseIds(dto.safeCourseIds(), id);

        existing.setNeptunCode(dto.neptunCode());
        existing.setFullName(dto.fullName());
        existing.setSemester(dto.semester());
        existing.setGpa(dto.gpa());
        existing.setScholarship(dto.scholarship());
        existing.setCourseIds(new HashSet<>(dto.safeCourseIds()));

        Student saved = studentRepository.save(existing);

        syncCourseMembership(saved.getId(), oldCourseIds, saved.getCourseIds());

        return toDto(saved);
    }

    public synchronized void delete(Long id) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));

        studentRepository.deleteById(id);
        syncCourseMembership(id, existing.getCourseIds(), Set.of());
    }

    public List<StudentDto> list(Integer minSemester) {
        return studentRepository.findBySemesterAtLeast(minSemester)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public StudentDto getById(Long id) {
        return toDto(studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id)));
    }

    private Student toModel(StudentDto dto, Long existingId) {
        return Student.builder()
                .id(existingId)
                .neptunCode(dto.neptunCode())
                .fullName(dto.fullName())
                .semester(dto.semester())
                .gpa(dto.gpa())
                .scholarship(dto.scholarship())
                .courseIds(new HashSet<>(dto.safeCourseIds()))
                .build();
    }

    private void validateCourseIds(Set<Long> courseIds, Long currentStudentId) {
        for (Long courseId : courseIds) {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + courseId));

            int currentCount = course.getStudentIds().size();
            boolean alreadyEnrolled = currentStudentId != null && course.getStudentIds().contains(currentStudentId);
            if (!alreadyEnrolled && currentCount >= course.getMaxStudents()) {
                throw new DomainValidationException("Course is full for id: " + courseId);
            }
        }
    }

    private void syncCourseMembership(Long studentId, Set<Long> oldCourseIds, Set<Long> newCourseIds) {
        for (Long oldCourseId : oldCourseIds) {
            if (!newCourseIds.contains(oldCourseId)) {
                courseRepository.findById(oldCourseId).ifPresent(course -> {
                    course.getStudentIds().remove(studentId);
                    courseRepository.save(course);
                });
            }
        }

        for (Long newCourseId : newCourseIds) {
            Course course = courseRepository.findById(newCourseId)
                    .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + newCourseId));

            if (course.getStudentIds().size() >= course.getMaxStudents() && !course.getStudentIds().contains(studentId)) {
                throw new DomainValidationException("Course is full for id: " + newCourseId);
            }

            if (!course.getStudentIds().contains(studentId)) {
                course.getStudentIds().add(studentId);
                courseRepository.save(course);
            }
        }
    }

    private StudentDto toDto(Student student) {
        return new StudentDto(
                student.getId(),
                student.getNeptunCode(),
                student.getFullName(),
                student.getSemester(),
                student.getGpa(),
                student.getScholarship(),
                new HashSet<>(student.getCourseIds())
        );
    }
}