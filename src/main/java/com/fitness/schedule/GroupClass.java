package com.fitness.schedule;

public class GroupClass extends FitnessClass {
    private int capacity;

    public GroupClass(String id, String name, String trainerId, String day, String startTime,
                      int durationMinutes, int capacity) {
        super(id, name, trainerId, day, startTime, durationMinutes);
        this.capacity = capacity;
    }

    @Override
    public String getClassType() { return "GROUP"; }

    @Override
    public int getCapacity() { return capacity; }
}
