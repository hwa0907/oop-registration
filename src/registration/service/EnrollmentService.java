package registration.service;

import registration.domain.course.Course;
import registration.domain.course.EnrollmentContext;
import registration.domain.course.Waitlistable;
import registration.domain.enrollment.Enrollment;
import registration.domain.student.Student;
import registration.exception.NotFoundException;
import registration.exception.RegistrationException;
import registration.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 수강신청·대기 신청·취소의 흐름을 맡는다: 과목 찾기 → 검사 → 등록 → 저장.
 * - 신청 자격 판단은 Course 에 맡기고, 서비스는 순서만 조율한다. (단일 책임 원칙)
 * - 저장소는 Repository 인터페이스로만 받는다. 메모리 저장소를 다른 것으로 바꿔도 이 클래스는 그대로다. (의존성 역전 원칙)
 */
public class EnrollmentService {
    private final Repository<Course> courseRepository;
    private final Repository<Enrollment> enrollmentRepository;

    public EnrollmentService(Repository<Course> courseRepository, Repository<Enrollment> enrollmentRepository) {
        this.courseRepository = Objects.requireNonNull(courseRepository);
        this.enrollmentRepository = Objects.requireNonNull(enrollmentRepository);
    }

    /** 수강신청. 자격이나 빈자리가 없으면 RegistrationException(하위 예외 포함)을 던진다. */
    public Enrollment enroll(Student student, String courseCode) {
        Course course = findCourse(courseCode);
        EnrollmentContext context = new EnrollmentContext(student, getEnrolledCourses(student));

        course.validateEnrollment(context);   // 과목 종류마다 다른 규칙으로 검사 (다형성)
        course.enroll(student);               // 신청 인원 +1, 전공필수는 대기 명단에서도 빠진다

        return enrollmentRepository.save(new Enrollment(student, course));
    }

    /** 대기 신청. 대기를 받는 과목(Waitlistable)만 가능하고, 대기 순번을 돌려준다. */
    public int joinWaitlist(Student student, String courseCode) {
        Course course = findCourse(courseCode);
        if (!(course instanceof Waitlistable)) {
            throw new RegistrationException(course.getName() + "은(는) 대기 신청을 받지 않는 과목입니다.");
        }
        Waitlistable waitlistable = (Waitlistable) course;   // 다운캐스팅

        // 대기도 신청 자격(선수과목, 중복, 학점 상한 등)이 있어야 할 수 있다.
        course.validateEligibility(new EnrollmentContext(student, getEnrolledCourses(student)));
        return waitlistable.joinWaitlist(student);
    }

    /** 수강 취소 또는 대기 취소. 결과 메시지를 돌려준다. */
    public String cancel(Student student, String courseCode) {
        Course course = findCourse(courseCode);
        String enrollmentId = Enrollment.idOf(student.getId(), course.getId());

        if (enrollmentRepository.findById(enrollmentId).isPresent()) {
            enrollmentRepository.delete(enrollmentId);
            course.drop();
            String message = course.getName() + " 수강 신청을 취소했습니다.";
            if (course instanceof Waitlistable && ((Waitlistable) course).getWaitlistSize() > 0) {
                message += " (빈자리는 대기 1순위 학생이 신청할 수 있습니다.)";
            }
            return message;
        }

        if (course instanceof Waitlistable) {
            Waitlistable waitlistable = (Waitlistable) course;
            if (waitlistable.getWaitlistPosition(student) > 0) {
                waitlistable.leaveWaitlist(student);
                return course.getName() + " 대기 신청을 취소했습니다.";
            }
        }

        throw new NotFoundException(course.getName() + "은(는) 신청하거나 대기 중인 과목이 아닙니다.");
    }

    /** 이번 학기에 신청한 과목 목록 (신청한 순서) */
    public List<Course> getEnrolledCourses(Student student) {
        List<Course> result = new ArrayList<>();
        for (Enrollment enrollment : enrollmentRepository.findAll()) {
            if (enrollment.getStudent().getId().equals(student.getId())) {
                result.add(enrollment.getCourse());
            }
        }
        return result;
    }

    /** 대기 중인 과목 목록 */
    public List<Course> getWaitlistedCourses(Student student) {
        List<Course> result = new ArrayList<>();
        for (Course course : courseRepository.findAll()) {
            if (course instanceof Waitlistable && ((Waitlistable) course).getWaitlistPosition(student) > 0) {
                result.add(course);
            }
        }
        return result;
    }

    /** 과목 코드로 과목을 찾는다. " cs201 "처럼 소문자나 앞뒤 공백이 섞여 있어도 찾는다. */
    private Course findCourse(String courseCode) {
        String code = courseCode.trim().toUpperCase();
        return courseRepository.findById(code)
                .orElseThrow(() -> new NotFoundException("과목 코드 " + code + "을(를) 찾을 수 없습니다."));
    }
}
