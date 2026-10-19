package com.fitness.schedule;

public abstract class FitnessClass {
    private String id;
    private String name;
    private String trainerId;
    private String day;
    private String startTime;
    private int durationMinutes;

    protected FitnessClass(String id, String name, String trainerId, String day, String startTime, int durationMinutes) {
        this.id = id;
        this.name = name;
        this.trainerId = trainerId;
        this.day = day;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes;
    }

    public static FitnessClass of(String type, String id, String name, String trainerId, String day,
                                  String startTime, int durationMinutes, int capacity) {
        return "PERSONAL".equalsIgnoreCase(type)
                ? new PersonalSession(id, name, trainerId, day, startTime, durationMinutes)
                : new GroupClass(id, name, trainerId, day, startTime, durationMinutes, capacity);
    }

    public abstract String getClassType();

    public abstract int getCapacity();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getTrainerId() { return trainerId; }
    public String getDay() { return day; }
    public String getStartTime() { return startTime; }
    public int getDurationMinutes() { return durationMinutes; }
}
