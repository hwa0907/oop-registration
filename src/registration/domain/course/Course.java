package registration.domain.course;

import registration.domain.Identifiable;
import registration.domain.student.Student;
import registration.exception.CapacityException;
import registration.exception.CreditLimitException;
import registration.exception.EligibilityException;

import java.util.Objects;

/**
 * 개설 과목의 공통 구조를 정의하는 추상 클래스.
 * - 은닉성: 신청 인원(enrolledCount)은 enroll()/drop()으로만 바뀌고 정원을 넘을 수 없다.
 * - 템플릿 메소드: validateEligibility()가 공통 검사 순서를 고정하고,
 *   과목 유형별 신청 자격(checkEligibility)은 하위 클래스가 구현한다.
 */
public abstract class Course implements Identifiable {
    private final String code;
    private final String name;
    private final String professor;
    private final int credits;
    private final int capacity;
    private int enrolledCount;

    protected Course(String code, String name, String professor, int credits, int capacity) {
        if (credits < 1 || credits > 4) {
            throw new IllegalArgumentException("학점은 1~4 사이여야 합니다.");
        }
        if (capacity < 1) {
            throw new IllegalArgumentException("정원은 1명 이상이어야 합니다.");
        }
        this.code = Objects.requireNonNull(code);
        this.name = Objects.requireNonNull(name);
        this.professor = Objects.requireNonNull(professor);
        this.credits = credits;
        this.capacity = capacity;
    }

    /** 빈자리 여부를 제외한 신청 자격 검사 (대기 신청에도 사용) */
    public final void validateEligibility(EnrollmentContext context) {
        Student student = context.student();
        if (student.hasCompleted(code)) {
            throw new EligibilityException(name + "은(는) 이미 이수한 과목입니다.");
        }
        if (context.isEnrolled(code)) {
            throw new EligibilityException(name + "은(는) 이미 신청한 과목입니다.");
        }
        int creditsAfter = context.currentCredits() + credits;
        if (creditsAfter > student.getMaxCredits()) {
            throw new CreditLimitException(String.format("신청 가능 학점을 초과합니다. (현재 %d + %d학점 > 최대 %d학점)",
                    context.currentCredits(), credits, student.getMaxCredits()));
        }
        checkEligibility(context);
    }

    /** 신청 자격과 빈자리까지 모두 검사 */
    public final void validateEnrollment(EnrollmentContext context) {
        validateEligibility(context);
        checkSeat(context.student());
    }

    /** 과목 유형별 신청 자격. 자격이 없으면 EligibilityException 을 던진다. */
    protected abstract void checkEligibility(EnrollmentContext context);

    /** 이수 구분 */
    public abstract CourseCategory category();

    /** 목록에 표시할 신청 조건 설명 */
    public abstract String getRequirementDescription();

    /** 빈자리 검사. 대기열이 있는 과목은 재정의해서 대기 순번을 적용한다. */
    protected void checkSeat(Student student) {
        if (isFull()) {
            throw new CapacityException(name + " 정원이 마감되었습니다. (" + enrolledCount + "/" + capacity + "명)");
        }
    }

    public final void enroll(Student student) {
        checkSeat(student);
        enrolledCount++;
        onEnrolled(student);
    }

    /** 신청이 확정된 뒤 하위 클래스가 추가로 할 일이 있으면 재정의한다. */
    protected void onEnrolled(Student student) {
    }

    public final void drop() {
        if (enrolledCount == 0) {
            throw new IllegalStateException(name + " 신청 인원이 없습니다.");
        }
        enrolledCount--;
    }

    public boolean isFull() {
        return enrolledCount >= capacity;
    }

    /** 목록에 표시할 인원 현황. 대기열이 있는 과목은 재정의해서 대기 인원도 보여준다. */
    public String getSeatStatus() {
        return enrolledCount + "/" + capacity + "명";
    }

    @Override
    public String getId() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getProfessor() {
        return professor;
    }

    public int getCredits() {
        return credits;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    @Override
    public String toString() {
        return code + " " + name;
    }
}
