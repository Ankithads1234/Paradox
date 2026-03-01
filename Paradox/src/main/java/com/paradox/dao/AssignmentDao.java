package com.paradox.dao;

import com.paradox.model.Assignment;

import java.util.List;
import java.util.Optional;

public interface AssignmentDao {

    Assignment save(Assignment assignment);

    Optional<Assignment> findById(Long id);

    List<Assignment> findAll();
}

