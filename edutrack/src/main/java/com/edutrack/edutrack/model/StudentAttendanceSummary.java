package com.edutrack.edutrack.model;

public class StudentAttendanceSummary {
    private String studentId;
    private String studentName;
    private int totalDays;
    private int attendedDays;
    private double percentage;
    private boolean atRisk;

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public int getTotalDays() { return totalDays; }
    public void setTotalDays(int totalDays) { this.totalDays = totalDays; }
    public int getAttendedDays() { return attendedDays; }
    public void setAttendedDays(int attendedDays) { this.attendedDays = attendedDays; }
    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
    public boolean isAtRisk() { return atRisk; }
    public void setAtRisk(boolean atRisk) { this.atRisk = atRisk; }
}