package com.example.springmvcdemo.instructor;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InstructorRepository {

    private final Map<Long, Instructor> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public Instructor save(Instructor instructor) {
        if (instructor.getId() == null) {
            instructor.setId(idSequence.getAndIncrement());
        }
        storage.put(instructor.getId(), instructor);
        return instructor;
    }

    public Optional<Instructor> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Instructor> findAll() {
        List<Instructor> result = new ArrayList<>(storage.values());
        result.sort(Comparator.comparing(Instructor::getId));
        return result;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public List<Instructor> findByDepartmentId(Long departmentId) {
        return storage.values().stream()
                .filter(i -> departmentId == null || departmentId.equals(i.getDepartmentId()))
                .sorted(Comparator.comparing(Instructor::getId))
                .toList();
    }
}
