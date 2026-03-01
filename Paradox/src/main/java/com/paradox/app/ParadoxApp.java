package com.paradox.app;

import com.paradox.dao.impl.AcademicRecordDaoImpl;
import com.paradox.dao.impl.AssignmentDaoImpl;
import com.paradox.dao.impl.AttendanceDaoImpl;
import com.paradox.dao.impl.IntegrityReportDaoImpl;
import com.paradox.dao.impl.StudentDaoImpl;
import com.paradox.dao.impl.SubmissionDaoImpl;
import com.paradox.model.AttendanceStatus;
import com.paradox.model.Student;
import com.paradox.model.SubmissionStatus;
import com.paradox.service.AcademicRecordService;
import com.paradox.service.AssignmentService;
import com.paradox.service.AttendanceService;
import com.paradox.service.IntegrityAnalysisService;
import com.paradox.service.StudentService;
import com.paradox.service.SubmissionService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Scanner;

public class ParadoxApp {

    private static final Scanner SCANNER = new Scanner(System.in);

    // Single DAO instances shared across services
    private static final StudentDaoImpl STUDENT_DAO = new StudentDaoImpl();
    private static final AcademicRecordDaoImpl ACADEMIC_DAO = new AcademicRecordDaoImpl();
    private static final AssignmentDaoImpl ASSIGNMENT_DAO = new AssignmentDaoImpl();
    private static final SubmissionDaoImpl SUBMISSION_DAO = new SubmissionDaoImpl();
    private static final AttendanceDaoImpl ATTENDANCE_DAO = new AttendanceDaoImpl();
    private static final IntegrityReportDaoImpl INTEGRITY_REPORT_DAO = new IntegrityReportDaoImpl();

    private static final StudentService STUDENT_SERVICE = new StudentService(STUDENT_DAO);
    private static final AcademicRecordService ACADEMIC_SERVICE =
            new AcademicRecordService(ACADEMIC_DAO, STUDENT_DAO);
    private static final AssignmentService ASSIGNMENT_SERVICE = new AssignmentService(ASSIGNMENT_DAO);
    private static final SubmissionService SUBMISSION_SERVICE =
            new SubmissionService(SUBMISSION_DAO, STUDENT_DAO, ASSIGNMENT_DAO);
    private static final AttendanceService ATTENDANCE_SERVICE =
            new AttendanceService(ATTENDANCE_DAO, STUDENT_DAO);
    private static final IntegrityAnalysisService INTEGRITY_SERVICE =
            new IntegrityAnalysisService(STUDENT_DAO, ACADEMIC_DAO, ATTENDANCE_DAO,
                    SUBMISSION_DAO, INTEGRITY_REPORT_DAO);

    private static Student currentUser = null;

    public static void main(String[] args) {
        printBanner();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Select option: ");
            switch (choice) {
                case 1 -> handleStudentRegistration();
                case 2 -> handleStudentLogin();
                case 3 -> handleAcademicRecordManagement();
                case 4 -> handleAssignmentAndSubmissions();
                case 5 -> handleAttendanceMonitoring();
                case 6 -> handleIntegrityAnalysis();
                case 7 -> handleLogout();
                case 0 -> {
                    System.out.println("Exiting PARADOX. Goodbye.");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void printBanner() {
        System.out.println("========================================");
        System.out.println("   PARADOX - Student Integrity Analyzer ");
        System.out.println("========================================");
        if (currentUser != null) {
            System.out.println("   Logged in as: " + currentUser.getFullName() + " (" + currentUser.getEnrollmentNo() + ")");
        }
    }

    private static void printMainMenu() {
        System.out.println();
        if (currentUser != null) {
            System.out.println("Logged in as: " + currentUser.getFullName() + " (" + currentUser.getEnrollmentNo() + ")");
        }
        System.out.println("Main Menu");
        System.out.println("---------");
        System.out.println("1. Student Registration");
        System.out.println("2. Student Login Authentication");
        System.out.println("3. Academic Record Management");
        System.out.println("4. Assignment & Submission Tracking");
        System.out.println("5. Attendance Monitoring");
        System.out.println("6. Integrity Analysis & Consistency Report");
        System.out.println("7. Logout");
        System.out.println("0. Exit");
    }

    /**
     * Resolves enrollment: if currentUser is set, optionally uses it; otherwise prompts for enrollment.
     * Returns null if user backs out.
     */
    private static String resolveEnrollment(String prompt) {
        if (currentUser != null) {
            System.out.print("Use logged-in student? (Y/n): ");
            String answer = SCANNER.nextLine().trim();
            if (answer.isEmpty() || "y".equalsIgnoreCase(answer) || "yes".equalsIgnoreCase(answer)) {
                return currentUser.getEnrollmentNo();
            }
        }
        return readString(prompt);
    }

    private static void handleLogout() {
        if (currentUser != null) {
            System.out.println("Logged out: " + currentUser.getFullName());
            currentUser = null;
        } else {
            System.out.println("No user logged in.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    private static String readSubmissionStatus() {
        while (true) {
            String input = readString("Status (ON_TIME/LATE/MISSING): ");
            SubmissionStatus status = SubmissionStatus.fromString(input);
            if (status != null) {
                return status.toDbValue();
            }
            if (input.isBlank()) {
                return null;
            }
            System.out.println("Invalid status. Valid: ON_TIME, LATE, MISSING");
        }
    }

    private static String readAttendanceStatus() {
        while (true) {
            String input = readString("Status (PRESENT/ABSENT): ");
            AttendanceStatus status = AttendanceStatus.fromString(input);
            if (status != null) {
                return status.toDbValue();
            }
            if (input.isBlank()) {
                return null;
            }
            System.out.println("Invalid status. Valid: PRESENT, ABSENT");
        }
    }

    private static void handleStudentRegistration() {
        System.out.println();
        System.out.println("[Student Registration]");
        try {
            String enrollmentNo = readString("Enrollment No: ");
            String fullName = readString("Full Name: ");
            String email = readString("Email: ");
            String password = readString("Password: ");
            String program = readString("Program (e.g., B.Tech CSE): ");
            String yearInput = readString("Year Level (1-4, optional - press Enter to skip): ");
            Integer yearLevel = null;
            if (!yearInput.isBlank()) {
                try {
                    yearLevel = Integer.parseInt(yearInput.trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid year level, saving without year.");
                }
            }

            Student saved = STUDENT_SERVICE.registerStudent(enrollmentNo, fullName, email, password, program, yearLevel);
            System.out.println("Student registered successfully with ID: " + saved.getId());
        } catch (IllegalArgumentException ex) {
            System.out.println("Registration failed: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("Unexpected error during registration: " + ex.getMessage());
        }
    }

    private static void handleStudentLogin() {
        System.out.println();
        System.out.println("[Student Login]");
        String identifier = readString("Email or Enrollment No: ");
        String password = readString("Password: ");

        try {
            Optional<Student> authenticated = STUDENT_SERVICE.authenticate(identifier, password);
            if (authenticated.isPresent()) {
                currentUser = authenticated.get();
                System.out.println("Login successful. Welcome, " + currentUser.getFullName() + " (" + currentUser.getEnrollmentNo() + ")");
            } else {
                System.out.println("Invalid credentials. Please try again.");
            }
        } catch (Exception ex) {
            System.out.println("Unexpected error during login: " + ex.getMessage());
        }
    }

    private static void handleAcademicRecordManagement() {
        while (true) {
            System.out.println();
            System.out.println("[Academic Record Management]");
            System.out.println("1. Add academic record");
            System.out.println("2. List records for student");
            System.out.println("3. Delete record by ID");
            System.out.println("0. Back");
            int choice = readInt("Select option: ");
            if (choice == 0) return;
            try {
                switch (choice) {
                    case 1 -> {
                        String enrollment = resolveEnrollment("Enrollment No: ");
                        if (enrollment == null || enrollment.isBlank()) continue;
                        String courseCode = readString("Course Code: ");
                        String courseName = readString("Course Name: ");
                        String semester = readString("Semester (e.g., 3rd Sem): ");
                        String grade = readString("Grade (e.g., A+): ");
                        String gpaStr = readString("GPA Points (0-10, optional): ");
                        Double gpa = null;
                        if (!gpaStr.isBlank()) {
                            gpa = Double.parseDouble(gpaStr);
                        }
                        var rec = ACADEMIC_SERVICE.addRecord(enrollment, courseCode, courseName, semester, grade, gpa);
                        System.out.println("Saved academic record with ID: " + rec.getId());
                    }
                    case 2 -> {
                        String enrollment = resolveEnrollment("Enrollment No: ");
                        if (enrollment == null || enrollment.isBlank()) continue;
                        var list = ACADEMIC_SERVICE.listForStudent(enrollment);
                        if (list.isEmpty()) {
                            System.out.println("No records found.");
                        } else {
                            list.forEach(System.out::println);
                        }
                    }
                    case 3 -> {
                        long id = readInt("Record ID to delete: ");
                        boolean deleted = ACADEMIC_SERVICE.deleteRecord(id);
                        System.out.println(deleted ? "Record deleted." : "Record not found.");
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void handleAssignmentAndSubmissions() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        while (true) {
            System.out.println();
            System.out.println("[Assignment & Submission Tracking]");
            System.out.println("1. Create assignment");
            System.out.println("2. List assignments");
            System.out.println("3. Add submission for student");
            System.out.println("4. List submissions for student");
            System.out.println("0. Back");
            int choice = readInt("Select option: ");
            if (choice == 0) return;
            try {
            switch (choice) {
                case 1 -> {
                    String courseCode = readString("Course Code: ");
                    String title = readString("Title: ");
                    String desc = readString("Description: ");
                    String dueStr = readString("Due DateTime (yyyy-MM-dd HH:mm): ");
                    LocalDateTime due = LocalDateTime.parse(dueStr, dtf);
                    int maxMarks = readInt("Max Marks: ");
                    var a = ASSIGNMENT_SERVICE.createAssignment(courseCode, title, desc, due, maxMarks);
                    System.out.println("Assignment created with ID: " + a.getId());
                }
                case 2 -> {
                    var list = ASSIGNMENT_SERVICE.listAssignments();
                    if (list.isEmpty()) {
                        System.out.println("No assignments found.");
                    } else {
                        list.forEach(System.out::println);
                    }
                }
                case 3 -> {
                    String enrollment = resolveEnrollment("Student Enrollment No: ");
                    if (enrollment == null || enrollment.isBlank()) continue;
                    long assignmentId = readInt("Assignment ID: ");
                    String subStr = readString("Submitted At (yyyy-MM-dd HH:mm, optional): ");
                    LocalDateTime submittedAt = null;
                    if (!subStr.isBlank()) {
                        submittedAt = LocalDateTime.parse(subStr, dtf);
                    }
                    String marksStr = readString("Marks Obtained (optional): ");
                    Integer marks = null;
                    if (!marksStr.isBlank()) {
                        marks = Integer.parseInt(marksStr);
                    }
                    String plagStr = readString("Plagiarism % (0-100, optional): ");
                    Double plag = null;
                    if (!plagStr.isBlank()) {
                        plag = Double.parseDouble(plagStr);
                    }
                    String status = readSubmissionStatus();
                    if (status == null) continue;
                    var sub = SUBMISSION_SERVICE.createSubmission(enrollment, assignmentId, submittedAt, marks, plag, status);
                    System.out.println("Submission recorded with ID: " + sub.getId());
                }
                case 4 -> {
                    String enrollment = resolveEnrollment("Student Enrollment No: ");
                    if (enrollment == null || enrollment.isBlank()) continue;
                    var list = SUBMISSION_SERVICE.listForStudent(enrollment);
                    if (list.isEmpty()) {
                        System.out.println("No submissions found.");
                    } else {
                        list.forEach(System.out::println);
                    }
                }
                default -> System.out.println("Invalid option.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void handleAttendanceMonitoring() {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (true) {
            System.out.println();
            System.out.println("[Attendance Monitoring]");
            System.out.println("1. Mark attendance");
            System.out.println("2. View attendance list");
            System.out.println("3. Attendance percentage (date range)");
            System.out.println("0. Back");
            int choice = readInt("Select option: ");
            if (choice == 0) return;
            try {
            switch (choice) {
                case 1 -> {
                    String enrollment = resolveEnrollment("Enrollment No: ");
                    if (enrollment == null || enrollment.isBlank()) continue;
                    String courseCode = readString("Course Code: ");
                    String dateStr = readString("Date (yyyy-MM-dd): ");
                    LocalDate date = LocalDate.parse(dateStr, df);
                    String status = readAttendanceStatus();
                    if (status == null) continue;
                    var r = ATTENDANCE_SERVICE.markAttendance(enrollment, courseCode, date, status);
                    System.out.println("Attendance recorded with ID: " + r.getId());
                }
                case 2 -> {
                    String enrollment = resolveEnrollment("Enrollment No: ");
                    if (enrollment == null || enrollment.isBlank()) continue;
                    String courseCode = readString("Course Code: ");
                    var list = ATTENDANCE_SERVICE.listAttendance(enrollment, courseCode);
                    if (list.isEmpty()) {
                        System.out.println("No attendance records found.");
                    } else {
                        list.forEach(System.out::println);
                    }
                }
                case 3 -> {
                    String enrollment = resolveEnrollment("Enrollment No: ");
                    if (enrollment == null || enrollment.isBlank()) continue;
                    String courseCode = readString("Course Code: ");
                    String fromStr = readString("From Date (yyyy-MM-dd): ");
                    String toStr = readString("To Date (yyyy-MM-dd): ");
                    LocalDate from = LocalDate.parse(fromStr, df);
                    LocalDate to = LocalDate.parse(toStr, df);
                    double pct = ATTENDANCE_SERVICE.calculateAttendancePercentage(enrollment, courseCode, from, to);
                    System.out.printf("Attendance between %s and %s: %.1f%%%n", fromStr, toStr, pct);
                }
                default -> System.out.println("Invalid option.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void handleIntegrityAnalysis() {
        System.out.println();
        System.out.println("[Integrity Analysis & Consistency Report]");
        String enrollment = resolveEnrollment("Student Enrollment No: ");
        if (enrollment == null || enrollment.isBlank()) return;
        try {
            var report = INTEGRITY_SERVICE.analyzeStudent(enrollment);
            System.out.println("Generated report:");
            System.out.println("Risk Level : " + report.getRiskLevel());
            System.out.println("Risk Score : " + report.getRiskScore());
            System.out.println("Summary    : " + report.getSummary());
            System.out.println("Details    : " + report.getDetails());
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}

