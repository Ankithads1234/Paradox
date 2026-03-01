package com.paradox.model;

import java.time.LocalDateTime;

public class Assignment {

    private Long id;
    private String courseCode;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private Integer maxMarks;

    public Assignment() {
    }

    public Assignment(Long id, String courseCode, String title, String description,
                      LocalDateTime dueDate, Integer maxMarks) {
        this.id = id;
        this.courseCode = courseCode;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.maxMarks = maxMarks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(Integer maxMarks) {
        this.maxMarks = maxMarks;
    }

    @Override
    public String toString() {
        return "Assignment{" +
                "id=" + id +
                ", courseCode='" + courseCode + '\'' +
                ", title='" + title + '\'' +
                ", dueDate=" + dueDate +
                ", maxMarks=" + maxMarks +
                '}';
    }
}

