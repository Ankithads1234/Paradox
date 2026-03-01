package com.paradox.dao;

import com.paradox.model.AcademicRecord;

import java.util.List;

public interface AcademicRecordDao {

    AcademicRecord save(AcademicRecord record);

    List<AcademicRecord> findByStudentId(Long studentId);

    boolean deleteById(Long id);
}

