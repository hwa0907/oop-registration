package registration.service;

import registration.domain.course.Course;
import registration.domain.course.EnrollmentContext;
import registration.domain.course.Waitlistable;
import registration.domain.enrollment.Enrollment;
import registration.domain.student.Student;
import registration.exception.CreditLimitException;
import registration.exception.NotFoundException;
import registration.exception.RegistrationException;
import registration.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 수강신청·대기 신청·취소·장바구니 일괄 신청의 흐름을 맡는다: 과목 찾기 → 검사 → 등록 → 저장.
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
        // 과목 종류마다 다른 규칙으로 검사 (다형성)
        validate(() -> course.validateEnrollment(contextFor(student, course)), student, course);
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
        validate(() -> course.validateEligibility(contextFor(student, course)), student, course);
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

    /** 장바구니에 담는다. 신청 자격은 담을 때가 아니라 일괄 신청할 때 검사한다. */
    public void addToCart(Student student, String courseCode) {
        Course course = findCourse(courseCode);
        student.getCart().add(course.getId());
    }

    public void removeFromCart(Student student, String courseCode) {
        student.getCart().remove(normalizeCode(courseCode));
    }

    /** 장바구니에 담긴 과목 목록 (담은 순서) */
    public List<Course> getCartCourses(Student student) {
        List<Course> result = new ArrayList<>();
        for (String code : student.getCart().getCourseCodes()) {
            result.add(findCourse(code));
        }
        return result;
    }

    /**
     * 장바구니를 담은 순서대로 신청한다. 한 과목이 실패해도 나머지는 계속 신청하고,
     * 성공한 과목만 장바구니에서 뺀다. 실패한 과목은 이유와 함께 장바구니에 남는다.
     */
    public List<EnrollmentResult> enrollCart(Student student) {
        List<String> codes = student.getCart().getCourseCodes();   // 복사본이라 반복 중에 장바구니를 바꿔도 안전하다.
        if (codes.isEmpty()) {
            throw new RegistrationException("장바구니가 비어 있습니다.");
        }

        List<EnrollmentResult> results = new ArrayList<>();
        for (String code : codes) {
            try {
                enroll(student, code);
                student.getCart().remove(code);
                results.add(new EnrollmentResult(code, true, "신청 완료"));
            } catch (RegistrationException e) {
                results.add(new EnrollmentResult(code, false, e.getMessage()));
            }
        }
        return results;
    }

    /** 이번 학기 신청 학점 합계 */
    public int getEnrolledCredits(Student student) {
        int sum = 0;
        for (Course course : getEnrolledCourses(student)) {
            sum += course.getCredits();
        }
        return sum;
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

    /**
     * 신청 검사에 쓸 정보: 이미 신청한 과목에 대기 중인 다른 과목까지 더한다.
     * 대기 과목의 학점을 미리 잡아 두지 않으면, 대기 1순위가 그사이 학점을 다 채워
     * 자리가 나도 신청하지 못하고, 1순위만 신청할 수 있는 규칙 때문에 빈자리가 계속 막힌다.
     * 지금 신청하려는 과목 자체는 빼야 "이미 신청한 과목"으로 잘못 걸리지 않는다.
     */
    private EnrollmentContext contextFor(Student student, Course target) {
        List<Course> courses = new ArrayList<>(getEnrolledCourses(student));
        for (Course waiting : getWaitlistedCourses(student)) {
            if (waiting != target) {
                courses.add(waiting);
            }
        }
        return new EnrollmentContext(student, courses);
    }

    /** 검사를 실행하고, 학점 초과일 때 대기 과목 학점이 포함됐으면 그 사실을 메시지에 덧붙인다. */
    private void validate(Runnable check, Student student, Course target) {
        try {
            check.run();
        } catch (CreditLimitException e) {
            int waitingCredits = 0;
            for (Course waiting : getWaitlistedCourses(student)) {
                if (waiting != target) {
                    waitingCredits += waiting.getCredits();
                }
            }
            if (waitingCredits == 0) {
                throw e;
            }
            throw new CreditLimitException(e.getMessage() + " (대기 중인 과목 " + waitingCredits + "학점 포함)");
        }
    }

    /** 과목 코드로 과목을 찾는다. " cs201 "처럼 소문자나 앞뒤 공백이 섞여 있어도 찾는다. */
    private Course findCourse(String courseCode) {
        String code = normalizeCode(courseCode);
        return courseRepository.findById(code)
                .orElseThrow(() -> new NotFoundException("과목 코드 " + code + "을(를) 찾을 수 없습니다."));
    }

    /** 과목 코드의 앞뒤 공백을 지우고 대문자로 바꾼다. 아무것도 입력하지 않았으면 입력 안내를 담은 예외를 던진다. */
    private String normalizeCode(String courseCode) {
        String code = courseCode.trim().toUpperCase();
        if (code.isEmpty()) {
            throw new RegistrationException("과목 코드를 입력하세요.");
        }
        return code;
    }
}
