package com.fitness.plan;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PlanService {
    private final PlanRepository repository;

    public PlanService(PlanRepository repository) {
        this.repository = repository;
    }

    public List<MembershipPlan> findAll() {
        return repository.findAll();
    }

    public Optional<MembershipPlan> findById(String id) {
        return repository.findById(id);
    }

    public List<MembershipPlan> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String k = keyword.toLowerCase().trim();
        return findAll().stream()
                .filter(p -> p.getId().toLowerCase().contains(k)
                        || p.getName().toLowerCase().contains(k)
                        || p.getDescription().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public MembershipPlan create(String type, String name, int months, double price, String description) {
        validate(name, months, price);
        MembershipPlan plan = MembershipPlan.of(type, repository.nextId("PL"), name, months, price, description);
        repository.save(plan);
        return plan;
    }

    public void update(String id, String type, String name, int months, double price, String description) {
        validate(name, months, price);
        if (repository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Plan not found");
        }
        repository.save(MembershipPlan.of(type, id, name, months, price, description));
    }

    public boolean delete(String id) {
        return repository.deleteById(id);
    }

    public Map<String, String> planNames() {
        return findAll().stream().collect(Collectors.toMap(MembershipPlan::getId, MembershipPlan::getName, (a, b) -> a));
    }

    private void validate(String name, int months, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Plan name is required");
        }
        if (months < 1 || months > 12) {
            throw new IllegalArgumentException("Duration must be between 1 and 12 months");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
    }
}
