package com.tarek.examora.services;

import com.tarek.examora.dtos.QuestionDto;
import com.tarek.examora.dtos.StudentPerformanceDto;
import com.tarek.examora.models.*;
import com.tarek.examora.models.enums.Role;
import com.tarek.examora.repositories.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TeacherService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public TeacherService(ExamRepository examRepository,
                          QuestionRepository questionRepository,
                          ResultRepository resultRepository,
                          CourseRepository courseRepository,
                          UserRepository userRepository) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public Set<Course> getCoursesByTeacher(String username) {
        User teacher = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher profile not found"));
        return teacher.getCourses();
    }

    public List<Exam> getExamsByTeacher(String username) {
        Set<Course> teacherCourses = getCoursesByTeacher(username);
        if (teacherCourses.isEmpty()) {
            return new ArrayList<>();
        }
        return examRepository.findByCourseIn(teacherCourses);
    }

    public List<User> getStudentsByTeacher(String username, String courseCode) {
        Set<Course> teacherCourses = getCoursesByTeacher(username);
        if (teacherCourses.isEmpty()) {
            return new ArrayList<>();
        }

        List<User> allStudents = userRepository.findByRole(Role.STUDENT);

        return allStudents.stream()
                .filter(student -> student.getCourses().stream().anyMatch(studentCourse -> {
                    boolean sharesCourse = teacherCourses.stream()
                            .anyMatch(tc -> tc.getId().equals(studentCourse.getId()));

                    if (courseCode != null && !courseCode.trim().isEmpty()) {
                        return sharesCourse && studentCourse.getCourseCode().equalsIgnoreCase(courseCode.trim());
                    }
                    return sharesCourse;
                }))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getTeacherDashboardStats(String username) {
        List<Exam> teacherExams = getExamsByTeacher(username);
        int totalExams = teacherExams.size();

        long pendingGrading = teacherExams.stream()
                .flatMap(exam -> resultRepository.findByExamCourseId(exam.getCourse().getId()).stream())
                .filter(res -> res.getMarksObtained() == null)
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("activeExams", totalExams);
        stats.put("pendingGrading", pendingGrading);
        stats.put("completedExams", totalExams - pendingGrading > 0 ? totalExams - pendingGrading : 0);
        return stats;
    }

    public List<Course> getAllRegisteredCourses() {
        return courseRepository.findAll();
    }

    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    public Question addQuestionToExam(QuestionDto dto) {
        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        Question question = new Question();
        question.setQuestionText(dto.getQuestionText());
        question.setQuestionType(dto.getQuestionType());
        question.setCorrectAnswer(dto.getCorrectAnswer());
        question.setExam(exam);

        if (dto.getOptions() != null && !dto.getOptions().isEmpty()) {
            question.setOptions(String.join(",", dto.getOptions()));
        } else if (dto.getQuestionType() == com.tarek.examora.models.enums.QuestionType.TRUE_FALSE) {
            question.setOptions("True,False");
        } else {
            question.setOptions(null);
        }

        return questionRepository.save(question);
    }

    public Result evaluateAndSubmitMarks(Long resultId, Double score, String feedback) {
        Result result = resultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Exam attempt record missing"));

        result.setMarksObtained(score);
        result.setTeacherFeedback(feedback);
        result.setGradedAt(LocalDateTime.now());
        return resultRepository.save(result);
    }

    public List<Result> getCourseExamReports(Long courseId) {
        return resultRepository.findByExamCourseId(courseId);
    }

    public Question updateQuestion(Long questionId, QuestionDto dto) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question entity not found"));

        question.setQuestionText(dto.getQuestionText());
        question.setQuestionType(dto.getQuestionType());
        question.setCorrectAnswer(dto.getCorrectAnswer());

        if (dto.getOptions() != null && !dto.getOptions().isEmpty()) {
            question.setOptions(String.join(",", dto.getOptions()));
        } else if (dto.getQuestionType() == com.tarek.examora.models.enums.QuestionType.TRUE_FALSE) {
            question.setOptions("True,False");
        } else {
            question.setOptions(null);
        }

        return questionRepository.save(question);
    }

    public void deleteQuestionFromExam(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question target missing"));
        questionRepository.delete(question);
    }

    public List<Question> getQuestionsByExam(Long examId) {
        return questionRepository.findByExamId(examId);
    }

    public void createQuestion(QuestionDto dto) {
        addQuestionToExam(dto);
    }

    public List<Result> getPendingSubmissions(String username) {
        Set<Course> teacherCourses = getCoursesByTeacher(username);
        if (teacherCourses.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> courseIds = teacherCourses.stream()
                .map(Course::getId)
                .collect(Collectors.toList());

        return resultRepository.findPendingGradingByCourseIds(courseIds);
    }

    public List<StudentPerformanceDto> getStudentPerformanceByCourse(String username, String courseCode) {
        User teacher = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Course targetCourse = teacher.getCourses().stream()
                .filter(c -> c.getCourseCode().equalsIgnoreCase(courseCode.trim()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Unauthorized or invalid course track"));

        List<User> allStudents = userRepository.findByRole(Role.STUDENT);
        List<User> enrolledStudents = allStudents.stream()
                .filter(student -> student.getCourses().stream()
                        .anyMatch(c -> c.getId().equals(targetCourse.getId())))
                .collect(Collectors.toList());

        List<Result> courseResults = resultRepository.findByExamCourseId(targetCourse.getId());

        return enrolledStudents.stream().map(student -> {
                    // 💡 FIXED: Safely maps the inner student relation instead of checking the plain Result ID track
                    List<Result> studentCourseResults = courseResults.stream()
                            .filter(r -> r.getStudent() != null && r.getStudent().getId().equals(student.getId()) && r.getMarksObtained() != null)
                            .collect(Collectors.toList());

                    Double percentage = 0.0;
                    if (!studentCourseResults.isEmpty()) {
                        double totalObtained = studentCourseResults.stream().mapToDouble(Result::getMarksObtained).sum();
                        double totalPossible = studentCourseResults.size() * 100.0;
                        percentage = (totalObtained / totalPossible) * 100.0;
                    }

                    return new StudentPerformanceDto(
                            student.getId(),
                            student.getName(),
                            targetCourse.getCourseCode(),
                            Math.round(percentage * 100.0) / 100.0
                    );
                })
                .sorted((s1, s2) -> Double.compare(s2.getPerformancePercentage(), s1.getPerformancePercentage()))
                .collect(Collectors.toList());
    }
}