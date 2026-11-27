package com.studentrecords.model;

public class Mark {

    private final int id;
    private final int studentId;
    private final String subject;
    private final String examName;
    private final double score;
    private final double maxScore;

    public Mark(int id, int studentId, String subject, String examName,
                double score, double maxScore) {
        this.id = id;
        this.studentId = studentId;
        this.subject = subject;
        this.examName = examName;
        this.score = score;
        this.maxScore = maxScore;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public String getSubject() { return subject; }
    public String getExamName() { return examName; }
    public double getScore() { return score; }
    public double getMaxScore() { return maxScore; }

    public double getPercentage() {
        return maxScore == 0 ? 0 : score * 100 / maxScore;
    }

    public String getGrade() {
        return gradeForPercentage(getPercentage());
    }

    public static String gradeForPercentage(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }
}
