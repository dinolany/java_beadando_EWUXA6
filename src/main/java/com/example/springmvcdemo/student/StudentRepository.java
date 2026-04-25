package com.example.springmvcdemo.student;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class StudentRepository {

    private final Map<Long, Student> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public Student save(Student student) {
        if (student.getId() == null) {
            student.setId(idSequence.getAndIncrement());
        }
        storage.put(student.getId(), student);
        return student;
    }

    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Student> findAll() {
        List<Student> result = new ArrayList<>(storage.values());
        result.sort(Comparator.comparing(Student::getId));
        return result;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public List<Student> findBySemesterAtLeast(Integer minSemester) {
        int min = minSemester == null ? 1 : minSemester;
        return storage.values().stream()
                .filter(s -> s.getSemester() >= min)
                .sorted(Comparator.comparing(Student::getId))
                .toList();
    }
}
