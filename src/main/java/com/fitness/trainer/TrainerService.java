package com.fitness.trainer;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TrainerService {
    private final TrainerRepository repository;

    public TrainerService(TrainerRepository repository) {
        this.repository = repository;
    }

    public List<Trainer> findAll() {
        return repository.findAll();
    }

    public Optional<Trainer> findById(String id) {
        return repository.findById(id);
    }

    public List<Trainer> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String k = keyword.toLowerCase().trim();
        return findAll().stream()
                .filter(t -> t.getId().toLowerCase().contains(k)
                        || t.getName().toLowerCase().contains(k)
                        || t.getSpecialization().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public Trainer create(String type, String name, String phone, String email,
                          String specialization, double rate, int hours) {
        validate(name, phone, email, rate, type, hours);
        Trainer trainer = Trainer.of(type, repository.nextId("T"), name.trim(), phone.trim(), email.trim(),
                specialization.trim(), rate, hours);
        repository.save(trainer);
        return trainer;
    }

    public void update(String id, String type, String name, String phone, String email,
                       String specialization, double rate, int hours) {
        validate(name, phone, email, rate, type, hours);
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Trainer not found");
        }
        repository.save(Trainer.of(type, id, name.trim(), phone.trim(), email.trim(), specialization.trim(), rate, hours));
    }

    public boolean delete(String id) {
        return repository.deleteById(id);
    }

    public Map<String, String> trainerNames() {
        return findAll().stream().collect(Collectors.toMap(Trainer::getId, Trainer::getName, (a, b) -> a));
    }

    private void validate(String name, String phone, String email, double rate, String type, int hours) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (phone == null || !phone.trim().matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must have exactly 10 digits");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Enter a valid email address");
        }
        if (rate <= 0) {
            throw new IllegalArgumentException("Salary or hourly rate must be greater than zero");
        }
        if ("PART_TIME".equalsIgnoreCase(type) && hours <= 0) {
            throw new IllegalArgumentException("Part-time trainers need hours per month");
        }
    }
}
