package com.tarek.examora.services;

import com.tarek.examora.dtos.AvailableExamResponse;
import com.tarek.examora.dtos.QuestionDto;
import com.tarek.examora.models.Exam;
import com.tarek.examora.models.Result;
import com.tarek.examora.models.User;
import com.tarek.examora.models.enums.Role;
import com.tarek.examora.repositories.ExamRepository;
import com.tarek.examora.repositories.ResultRepository;
import com.tarek.examora.repositories.QuestionRepository;
import com.tarek.examora.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final UserRepository userRepository;
    private final ExamRepository examRepository;
    private final ResultRepository resultRepository;
    private final QuestionRepository questionRepository;

    public StudentService(UserRepository userRepository,
                          ExamRepository examRepository,
                          ResultRepository resultRepository,
                          QuestionRepository questionRepository) {
        this.userRepository = userRepository;
        this.examRepository = examRepository;
        this.resultRepository = resultRepository;
        this.questionRepository = questionRepository;
    }

    /**
     * 🟢 Live Available Exams: Available from the exact start time until the strict cutoff window closes.
     * Cutoff = scheduledTime + durationMinutes. Students can still click and enter late!
     */
    public List<AvailableExamResponse> getLiveAvailableExams(String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Student record missing"));

        LocalDateTime now = LocalDateTime.now();
        List<Exam> exams = examRepository.findByCourseIn(student.getCourses());

        return exams.stream()
                .filter(exam -> {
                    LocalDateTime start = exam.getScheduledTime();
                    LocalDateTime absoluteEnd = start.plusMinutes(exam.getDurationMinutes());

                    // Must be between start and absolute deadline, and NOT already submitted
                    boolean withinActiveWindow = (now.isAfter(start) || now.isEqual(start)) && now.isBefore(absoluteEnd);
                    boolean notYetSubmitted = resultRepository.findByStudentIdAndExamId(student.getId(), exam.getId()).isEmpty();

                    return withinActiveWindow && notYetSubmitted;
                })
                .map(exam -> mapToAvailableExamResponse(exam, student))
                .collect(Collectors.toList());
    }

    /**
     * 🔵 Upcoming Exams: Simple filter checking if the scheduled start milestone is still in the future.
     */
    public List<AvailableExamResponse> getUpcomingExams(String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Student record missing"));

        LocalDateTime now = LocalDateTime.now();
        List<Exam> exams = examRepository.findByCourseIn(student.getCourses());

        return exams.stream()
                .filter(exam -> exam.getScheduledTime().isAfter(now))
                .map(exam -> mapToAvailableExamResponse(exam, student))
                .collect(Collectors.toList());
    }

    /**
     * 🔴 Missed Exams: An exam moves here ONLY after the full window (scheduledTime + durationMinutes)
     * has passed, provided the student never submitted an attempt.
     */
    public List<AvailableExamResponse> getMissedExams(String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Student record missing"));

        LocalDateTime now = LocalDateTime.now();
        List<Exam> exams = examRepository.findByCourseIn(student.getCourses());

        return exams.stream()
                .filter(exam -> {
                    LocalDateTime absoluteEnd = exam.getScheduledTime().plusMinutes(exam.getDurationMinutes());

                    // If the absolute time window has completely passed
                    if (now.isAfter(absoluteEnd) || now.isEqual(absoluteEnd)) {
                        // And no result entry exists -> It was missed
                        return resultRepository.findByStudentIdAndExamId(student.getId(), exam.getId()).isEmpty();
                    }
                    return false;
                })
                .map(exam -> mapToAvailableExamResponse(exam, student))
                .collect(Collectors.toList());
    }

    /**
     * 🔒 Secure Exam Submission: Supports early submissions at any point, but forcefully throws
     * an exception if a payload arrives after the scheduledTime + durationMinutes (with a 5s latency grace buffer).
     */
    public Result processExamSubmission(Long examId, String username, Map<Long, String> clientAnswers) {
        // Fetch objects safely straight from your repository interfaces
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Student record missing"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam instance missing"));

        // Guardrail: Confirm deadline constraints
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime absoluteCutoffTime = exam.getScheduledTime().plusMinutes(exam.getDurationMinutes());
        if (now.isAfter(absoluteCutoffTime.plusSeconds(5))) {
            throw new RuntimeException("Submission rejected. Time window expired.");
        }

        // Instantiation mapping
        Result result = new Result();
        result.setStudent(student);
        result.setExam(exam);
        result.setAnswersMap(clientAnswers); // 🌟 Maps perfectly to your @ElementCollection field!
        result.setSubmittedAt(now);
        result.setChallenged(false);

        // Run objective grading loop automatically here for MCQ parts if required...

        return resultRepository.save(result);
    }

    public Result submitExamAnswers(Result submission) {
        if (submission.getExam() == null || submission.getStudent() == null) {
            throw new RuntimeException("Invalid submission context payload mapping.");
        }

        // 1. Fetch the FULL Exam definition straight from MySQL to eliminate client-side payload forging
        Exam exam = examRepository.findById(submission.getExam().getId())
                .orElseThrow(() -> new RuntimeException("Exam reference target not found."));

        // 2. Fetch the FULL Student profile straight from MySQL to ensure records line up accurately
        User student = userRepository.findById(submission.getStudent().getId())
                .orElseThrow(() -> new RuntimeException("Student reference target not found."));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime absoluteCutoffTime = exam.getScheduledTime().plusMinutes(exam.getDurationMinutes());

        // 3. Enforce strict time-window guardrail (+5 second network latency buffer)
        if (now.isAfter(absoluteCutoffTime.plusSeconds(5))) {
            throw new RuntimeException("Security Violation: Assessment submission rejected. The operational session time window has closed.");
        }

        // 4. Ensure duplicate entries cannot be injected
        boolean alreadyExists = !resultRepository.findByStudentIdAndExamId(student.getId(), exam.getId()).isEmpty();
        if (alreadyExists) {
            throw new RuntimeException("Operation Aborted: A graded record already exists for this assessment token.");
        }

        // 5. Hydrate the entities fully into the Result model so Hibernate saves a complete data row
        submission.setExam(exam);
        submission.setStudent(student);
        submission.setSubmittedAt(now); // Automatically matches your system audit trail

        return resultRepository.save(submission);
    }

    public List<Result> getStudentResultHistoryByUsername(String username) {
        User student = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Missing profile"));
        return resultRepository.findByStudentId(student.getId());
    }

    public List<com.tarek.examora.models.Course> getCoursesByStudentUsername(String username) {
        User student = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("Missing profile"));
        return List.copyOf(student.getCourses());
    }

    public List<Exam> getPracticeExamsList() { return examRepository.findAll(); }

    public Result getResultForCertificate(Long resultId) { return resultRepository.findById(resultId).orElseThrow(() -> new RuntimeException("Missing profile")); }

    public Result challengeExamResult(Long resultId, String reason) {
        Result result = resultRepository.findById(resultId).orElseThrow(() -> new RuntimeException("Result not found"));
        result.setChallenged(true);
        result.setChallengeReason(reason);
        return resultRepository.save(result);
    }

    public AvailableExamResponse getExamDetailsForStudent(Long examId, String username) {

        System.out.println(username+"Howwwwwwwwwww "+examId);
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Student record missing"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found with ID: " + examId));

        if (!student.getCourses().contains(exam.getCourse())) {
            throw new RuntimeException("Unauthorized access to this course assessment domain.");
        }

        // Verify the student isn't trying to fetch questions for an exam whose window closed
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime absoluteEnd = exam.getScheduledTime().plusMinutes(exam.getDurationMinutes());
        if (now.isAfter(absoluteEnd)) {
            throw new RuntimeException("Access Denied: Cannot retrieve question nodes for an expired exam session.");
        }

        AvailableExamResponse response = mapToAvailableExamResponse(exam, student);

        List<QuestionDto> questionDtos = questionRepository.findByExamId(examId).stream().map(q -> {
            List<String> parsedOptions = java.util.Collections.emptyList();
            if (q.getOptions() != null && !q.getOptions().isBlank()) {
                parsedOptions = Arrays.stream(q.getOptions().split(","))
                        .map(String::trim)
                        .collect(Collectors.toList());
            }
            return new QuestionDto(q.getId(), q.getQuestionText(), q.getQuestionType(), parsedOptions, q.getCorrectAnswer(), exam.getId());
        }).collect(Collectors.toList());

        response.setQuestions(questionDtos);
        return response;
    }

    private AvailableExamResponse mapToAvailableExamResponse(Exam exam, User student) {
        String teacherName = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.TEACHER && u.getCourses().contains(exam.getCourse()))
                .map(User::getName)
                .findFirst()
                .orElse("Department Faculty");

        return new AvailableExamResponse(
                exam.getId(),
                exam.getTitle(),
                exam.getExamType(),
                exam.getScheduledTime(),
                exam.getDurationMinutes(),
                exam.getCourse().getId(),
                exam.getCourse().getCourseCode(),
                exam.getCourse().getCourseName(),
                teacherName,
                new java.util.ArrayList<>()
        );
    }
    public AvailableExamResponse getPracticeExamDetails(Long examId, String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Student record missing"));

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        // Return the response without checking if the exam is expired
        AvailableExamResponse response = mapToAvailableExamResponse(exam, student);

        List<QuestionDto> questionDtos = questionRepository.findByExamId(examId).stream().map(q -> {
            List<String> parsedOptions = (q.getOptions() != null && !q.getOptions().isBlank())
                    ? Arrays.stream(q.getOptions().split(",")).map(String::trim).collect(Collectors.toList())
                    : java.util.Collections.emptyList();

            return new QuestionDto(q.getId(), q.getQuestionText(), q.getQuestionType(), parsedOptions, q.getCorrectAnswer(), exam.getId());
        }).collect(Collectors.toList());

        response.setQuestions(questionDtos);
        return response;
    }
}