package model;

import java.io.Serializable;

public class UserProfile implements Serializable {
    private String name;
    private int age;
    private String gender;
    private double heightCm;
    private double weightKg;
    private double bmi;
    private String bmiCategory;
    private String fitnessAnalysis;
    private long timestamp;
    
    
    // Getters and setters
    public void setName(String name) { this.name = name; }
    public String getName() { return name; }
    public void setAge(int age) { this.age = age; }
    public int getAge() { return age; }
    public void setGender(String gender) { this.gender = gender; }
    public String getGender() { return gender; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }
    public double getHeightCm() { return heightCm; }
    public void setweightKg(double weightKg) { this.weightKg = weightKg; }
    public double getWeightKg() { return weightKg; }
    public double getBmi() { return bmi; }
    public void setBmi(double bmi) { this.bmi = bmi; }
    public String getBmiCategory() { return bmiCategory; }
    public void setBmiCategory(String category) { this.bmiCategory = category; }
    public String getFitnessAnalysis() { return fitnessAnalysis; }
    public void setFitnessAnalysis(String analysis) { this.fitnessAnalysis = analysis; }
    public long getTimestamp() { return timestamp; }
}