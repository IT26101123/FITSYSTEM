package com.fitness.schedule;

public class PersonalSession extends FitnessClass {
    public PersonalSession(String id, String name, String trainerId, String day, String startTime, int durationMinutes) {
        super(id, name, trainerId, day, startTime, durationMinutes);
    }

    @Override
    public String getClassType() { return "PERSONAL"; }

    @Override
    public int getCapacity() { return 1; }
}
