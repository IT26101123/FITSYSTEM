package com.fitness.schedule;

import com.fitness.trainer.TrainerService;
import com.fitness.trainer.TrainerUsageChecker;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClassService implements TrainerUsageChecker {
    public static final List<String> DAYS =
            List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

    private final ClassRepository repository;
    private final TrainerService trainerService;

    public ClassService(ClassRepository repository, TrainerService trainerService) {
        this.repository = repository;
        this.trainerService = trainerService;
    }

    public List<FitnessClass> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingInt((FitnessClass c) -> DAYS.indexOf(c.getDay()))
                        .thenComparing(FitnessClass::getStartTime))
                .collect(Collectors.toList());
    }

    public Optional<FitnessClass> findById(String id) {
        return repository.findById(id);
    }

    @Override
    public boolean hasClasses(String trainerId) {
        return !findByTrainer(trainerId).isEmpty();
    }

    public List<FitnessClass> findByTrainer(String trainerId) {
        return findAll().stream().filter(c -> c.getTrainerId().equals(trainerId)).collect(Collectors.toList());
    }

    public List<FitnessClass> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String k = keyword.toLowerCase().trim();
        Map<String, String> trainers = trainerService.trainerNames();
        return findAll().stream()
                .filter(c -> c.getId().toLowerCase().contains(k)
                        || c.getName().toLowerCase().contains(k)
                        || c.getDay().toLowerCase().contains(k)
                        || trainers.getOrDefault(c.getTrainerId(), "").toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public Map<String, String> classNames() {
        return repository.findAll().stream()
                .collect(Collectors.toMap(FitnessClass::getId, FitnessClass::getName, (a, b) -> a));
    }

    public FitnessClass create(String type, String name, String trainerId, String day,
                               String startTime, int duration, int capacity) {
        validate(name, trainerId, day, startTime, duration, type, capacity);
        FitnessClass fitnessClass = FitnessClass.of(type, repository.nextId("C"), name.trim(), trainerId, day,
                startTime, duration, capacity);
        repository.save(fitnessClass);
        return fitnessClass;
    }

    public void update(String id, String type, String name, String trainerId, String day,
                       String startTime, int duration, int capacity) {
        validate(name, trainerId, day, startTime, duration, type, capacity);
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Class not found");
        }
        repository.save(FitnessClass.of(type, id, name.trim(), trainerId, day, startTime, duration, capacity));
    }

    public boolean delete(String id) {
        return repository.deleteById(id);
    }

    private void validate(String name, String trainerId, String day, String startTime,
                          int duration, String type, int capacity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Class name is required");
        }
        if (trainerService.findById(trainerId).isEmpty()) {
            throw new IllegalArgumentException("Select a trainer for this class");
        }
        if (!DAYS.contains(day)) {
            throw new IllegalArgumentException("Select a valid day");
        }
        if (startTime == null || !startTime.matches("\\d{2}:\\d{2}")) {
            throw new IllegalArgumentException("Enter the start time");
        }
        if (duration < 15) {
            throw new IllegalArgumentException("Duration must be at least 15 minutes");
        }
        if (!"PERSONAL".equalsIgnoreCase(type) && capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
    }
}
