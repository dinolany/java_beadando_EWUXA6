package com.example.springmvcdemo.course;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CourseRepository {

    private final Map<Long, Course> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public Course save(Course course) {
        if (course.getId() == null) {
            course.setId(idSequence.getAndIncrement());
        }
        storage.put(course.getId(), course);
        return course;
    }

    public Optional<Course> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Course> findAll() {
        List<Course> result = new ArrayList<>(storage.values());
        result.sort(Comparator.comparing(Course::getId));
        return result;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public List<Course> findByCreditAtLeast(Integer minCredit) {
        int min = minCredit == null ? 0 : minCredit;
        return storage.values().stream()
                .filter(c -> c.getCredit() >= min)
                .sorted(Comparator.comparing(Course::getId))
                .toList();
    }
}
