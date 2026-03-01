package com.paradox.service;

import com.paradox.dao.AssignmentDao;
import com.paradox.model.Assignment;

import java.time.LocalDateTime;
import java.util.List;

public class AssignmentService {

    private final AssignmentDao assignmentDao;

    public AssignmentService(AssignmentDao assignmentDao) {
        this.assignmentDao = assignmentDao;
    }

    public Assignment createAssignment(String courseCode,
                                       String title,
                                       String description,
                                       LocalDateTime dueDate,
                                       int maxMarks) {
        Assignment a = new Assignment();
        a.setCourseCode(courseCode);
        a.setTitle(title);
        a.setDescription(description);
        a.setDueDate(dueDate);
        a.setMaxMarks(maxMarks);
        return assignmentDao.save(a);
    }

    public List<Assignment> listAssignments() {
        return assignmentDao.findAll();
    }
}

