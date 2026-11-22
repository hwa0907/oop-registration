package registration.service;

import registration.domain.course.Course;
import registration.domain.student.Student;
import registration.graduation.GraduationAudit;
import registration.graduation.RequirementStatus;
import registration.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 졸업요건 확인: 학생의 이수 과목 코드를 Course 로 바꾸고, 이번 학기 신청 과목과 함께 GraduationAudit 에 넘긴다.
 * 저장소가 필요한 일(코드 → 과목)은 서비스가, 요건 계산은 GraduationAudit 이 맡는다. (단일 책임 원칙)
 */
public class GraduationService {
    private final Repository<Course> courseRepository;
    private final EnrollmentService enrollmentService;
    private final GraduationAudit audit;

    public GraduationService(Repository<Course> courseRepository, EnrollmentService enrollmentService,
                             GraduationAudit audit) {
        this.courseRepository = Objects.requireNonNull(courseRepository);
        this.enrollmentService = Objects.requireNonNull(enrollmentService);
        this.audit = Objects.requireNonNull(audit);
    }

    public List<RequirementStatus> check(Student student) {
        List<Course> completed = new ArrayList<>();
        for (String code : student.getCompletedCourseCodes()) {
            Optional<Course> course = courseRepository.findById(code);
            if (course.isPresent()) {   // 이번 학기에 개설되지 않은 과목은 학점 정보를 알 수 없어서 제외한다.
                completed.add(course.get());
            }
        }
        List<Course> current = enrollmentService.getEnrolledCourses(student);
        return audit.audit(completed, current);
    }
}
