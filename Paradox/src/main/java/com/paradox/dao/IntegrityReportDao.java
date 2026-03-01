package com.paradox.dao;

import com.paradox.model.IntegrityReport;

import java.util.List;

public interface IntegrityReportDao {

    IntegrityReport save(IntegrityReport report);

    List<IntegrityReport> findByStudentId(Long studentId);
}

