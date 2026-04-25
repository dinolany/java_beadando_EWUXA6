package com.example.springmvcdemo.department;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class DepartmentRepository {

    private final Map<Long, Department> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public Department save(Department department) {
        if (department.getId() == null) {
            department.setId(idSequence.getAndIncrement());
        }
        storage.put(department.getId(), department);
        return department;
    }

    public Optional<Department> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Department> findAll() {
        List<Department> result = new ArrayList<>(storage.values());
        result.sort(Comparator.comparing(Department::getId));
        return result;
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public List<Department> findByNameContains(String namePart) {
        String filter = namePart == null ? "" : namePart.toLowerCase();
        return storage.values().stream()
                .filter(d -> d.getName().toLowerCase().contains(filter))
                .sorted(Comparator.comparing(Department::getId))
                .toList();
    }
}
