package com.paradox.dao;

import com.paradox.model.Submission;

import java.util.List;

public interface SubmissionDao {

    Submission save(Submission submission);

    List<Submission> findByStudentId(Long studentId);
}

