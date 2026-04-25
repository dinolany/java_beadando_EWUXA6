package com.example.springmvcdemo.course;

import com.example.springmvcdemo.common.DomainValidationException;
import com.example.springmvcdemo.common.EntityNotFoundException;
import com.example.springmvcdemo.instructor.Instructor;
import com.example.springmvcdemo.instructor.InstructorRepository;
import com.example.springmvcdemo.student.Student;
import com.example.springmvcdemo.student.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;

    public synchronized CourseDto create(CourseDto dto) {
        validateInstructor(dto.instructorId());
        validateStudentIds(dto.safeStudentIds(), dto.maxStudents());

        Course course = toModel(dto, null);
        Course saved = courseRepository.save(course);

        syncInstructorMembership(saved.getId(), null, saved.getInstructorId());
        syncStudentMembership(saved.getId(), Set.of(), saved.getStudentIds(), saved.getMaxStudents());

        return toDto(saved);
    }

    public synchronized CourseDto update(Long id, CourseDto dto) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));

        Long oldInstructorId = existing.getInstructorId();
        Set<Long> oldStudentIds = new HashSet<>(existing.getStudentIds());

        validateInstructor(dto.instructorId());
        validateStudentIds(dto.safeStudentIds(), dto.maxStudents());

        existing.setCode(dto.code());
        existing.setTitle(dto.title());
        existing.setCredit(dto.credit());
        existing.setMaxStudents(dto.maxStudents());
        existing.setInstructorId(dto.instructorId());
        existing.setStudentIds(new HashSet<>(dto.safeStudentIds()));

        Course saved = courseRepository.save(existing);

        syncInstructorMembership(saved.getId(), oldInstructorId, saved.getInstructorId());
        syncStudentMembership(saved.getId(), oldStudentIds, saved.getStudentIds(), saved.getMaxStudents());

        return toDto(saved);
    }

    public synchronized void delete(Long id) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id));

        courseRepository.deleteById(id);
        syncInstructorMembership(id, existing.getInstructorId(), null);
        syncStudentMembership(id, existing.getStudentIds(), Set.of(), existing.getMaxStudents());
    }

    public List<CourseDto> list(Integer minCredit) {
        return courseRepository.findByCreditAtLeast(minCredit)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public CourseDto getById(Long id) {
        return toDto(courseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + id)));
    }

    private Course toModel(CourseDto dto, Long existingId) {
        return Course.builder()
                .id(existingId)
                .code(dto.code())
                .title(dto.title())
                .credit(dto.credit())
                .maxStudents(dto.maxStudents())
                .instructorId(dto.instructorId())
                .studentIds(new HashSet<>(dto.safeStudentIds()))
                .build();
    }

    private void validateInstructor(Long instructorId) {
        if (instructorId != null) {
            instructorRepository.findById(instructorId)
                    .orElseThrow(() -> new EntityNotFoundException("Instructor not found with id: " + instructorId));
        }
    }

    private void validateStudentIds(Set<Long> studentIds, Integer maxStudents) {
        if (studentIds.size() > maxStudents) {
            throw new DomainValidationException("Number of students cannot exceed maxStudents");
        }

        for (Long studentId : studentIds) {
            studentRepository.findById(studentId)
                    .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        }
    }

    private void syncInstructorMembership(Long courseId, Long oldInstructorId, Long newInstructorId) {
        if (oldInstructorId != null) {
            instructorRepository.findById(oldInstructorId).ifPresent(instructor -> {
                instructor.getCourseIds().remove(courseId);
                instructorRepository.save(instructor);
            });
        }
        if (newInstructorId != null) {
            Instructor newInstructor = instructorRepository.findById(newInstructorId)
                    .orElseThrow(() -> new EntityNotFoundException("Instructor not found with id: " + newInstructorId));
            if (!newInstructor.getCourseIds().contains(courseId)) {
                newInstructor.getCourseIds().add(courseId);
                instructorRepository.save(newInstructor);
            }
        }
    }

    private void syncStudentMembership(Long courseId, Set<Long> oldStudentIds, Set<Long> newStudentIds, Integer maxStudents) {
        if (newStudentIds.size() > maxStudents) {
            throw new DomainValidationException("Number of students cannot exceed maxStudents");
        }

        for (Long oldStudentId : oldStudentIds) {
            if (!newStudentIds.contains(oldStudentId)) {
                studentRepository.findById(oldStudentId).ifPresent(student -> {
                    student.getCourseIds().remove(courseId);
                    studentRepository.save(student);
                });
            }
        }

        for (Long newStudentId : newStudentIds) {
            Student student = studentRepository.findById(newStudentId)
                    .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + newStudentId));
            if (!student.getCourseIds().contains(courseId)) {
                student.getCourseIds().add(courseId);
                studentRepository.save(student);
            }
        }
    }

    private CourseDto toDto(Course course) {
        return new CourseDto(
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getCredit(),
                course.getMaxStudents(),
                course.getInstructorId(),
                new HashSet<>(course.getStudentIds())
        );
    }
}