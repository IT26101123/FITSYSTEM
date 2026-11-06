package com.fitness.trainer;

public class FullTimeTrainer extends Trainer {
    private double monthlySalary;

    public FullTimeTrainer(String id, String name, String phone, String email,
                           String specialization, double monthlySalary) {
        super(id, name, phone, email, specialization);
        this.monthlySalary = monthlySalary;
    }

    @Override
    public String getTrainerType() { return "FULL_TIME"; }

    @Override
    public double calculateMonthlyPay() { return monthlySalary; }

    @Override
    public double getRate() { return monthlySalary; }

    @Override
    public int getHours() { return 0; }
}
