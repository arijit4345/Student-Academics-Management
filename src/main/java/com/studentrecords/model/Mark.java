package com.studentrecords.model;

public class Mark {
    private final int id, studentId;
    private final String subject, examName;
    private final double score, maxScore;

    public Mark(int id, int studentId, String subject, String examName, double score, double maxScore) {
        this.id = id;
        this.studentId = studentId;
        this.subject = subject;
        this.examName = examName;
        this.score = score;
        this.maxScore = maxScore;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getSubject() {
        return subject;
    }

    public String getExamName() {
        return examName;
    }

    public double getScore() {
        return score;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public double getPercentage() {
        return maxScore == 0 ? 0 : score * 100.0 / maxScore;
    }

    public String getGrade() {
        double p = getPercentage();
        return p >= 90 ? "A+" : p >= 80 ? "A" : p >= 70 ? "B" : p >= 60 ? "C" : p >= 50 ? "D" : "F";
    }
}
