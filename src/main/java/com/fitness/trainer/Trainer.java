package com.fitness.trainer;

public abstract class Trainer {
    private String id;
    private String name;
    private String phone;
    private String email;
    private String specialization;

    protected Trainer(String id, String name, String phone, String email, String specialization) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.specialization = specialization;
    }

    public static Trainer of(String type, String id, String name, String phone, String email,
                             String specialization, double rate, int hours) {
        return "PART_TIME".equalsIgnoreCase(type)
                ? new PartTimeTrainer(id, name, phone, email, specialization, rate, hours)
                : new FullTimeTrainer(id, name, phone, email, specialization, rate);
    }

    public abstract String getTrainerType();

    public abstract double calculateMonthlyPay();

    public abstract double getRate();

    public abstract int getHours();

    public String getSpecialization() { return specialization; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
}
