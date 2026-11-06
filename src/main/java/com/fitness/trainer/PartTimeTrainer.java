package com.fitness.trainer;

public class PartTimeTrainer extends Trainer {
    private double hourlyRate;
    private int hoursPerMonth;

    public PartTimeTrainer(String id, String name, String phone, String email,
                           String specialization, double hourlyRate, int hoursPerMonth) {
        super(id, name, phone, email, specialization);
        this.hourlyRate = hourlyRate;
        this.hoursPerMonth = hoursPerMonth;
    }

    @Override
    public String getTrainerType() { return "PART_TIME"; }

    @Override
    public double calculateMonthlyPay() { return hourlyRate * hoursPerMonth; }

    @Override
    public double getRate() { return hourlyRate; }

    @Override
    public int getHours() { return hoursPerMonth; }
}
