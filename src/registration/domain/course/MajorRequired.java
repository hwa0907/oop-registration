package registration.domain.course;

import registration.domain.student.Student;
import registration.exception.CapacityException;
import registration.exception.EligibilityException;
import registration.exception.RegistrationException;

import java.util.ArrayList;
import java.util.List;

/**
 * 전공필수: 선수과목을 모두 이수해야 신청할 수 있고, 정원이 차면 대기 신청을 받는다.
 * 빈자리가 생겨도 대기자가 있으면 대기 1순위만 신청할 수 있다. (자동 배정은 하지 않음)
 * 대기 규칙은 Course 의 hook 메소드(checkSeat, onEnrolled)만 재정의해서 추가했다.
 */
public class MajorRequired extends Course implements Waitlistable {
    public static final int MAX_WAITLIST = 5;

    private final List<String> prerequisiteCodes;
    private final List<String> waitlist = new ArrayList<>();   // 학번, 먼저 신청한 순서

    public MajorRequired(String code, String name, String professor, int credits, int capacity,
                         List<String> prerequisiteCodes) {
        super(code, name, professor, credits, capacity);
        this.prerequisiteCodes = List.copyOf(prerequisiteCodes);
    }

    @Override
    protected void checkEligibility(EnrollmentContext context) {
        List<String> missing = prerequisiteCodes.stream()
                .filter(code -> !context.student().hasCompleted(code))
                .toList();
        if (!missing.isEmpty()) {
            throw new EligibilityException(getName() + " 선수과목을 이수하지 않았습니다: " + String.join(", ", missing));
        }
    }

    @Override
    protected void checkSeat(Student student) {
        super.checkSeat(student);
        if (!waitlist.isEmpty() && !waitlist.get(0).equals(student.getId())) {
            throw new CapacityException(getName() + "은(는) 대기자가 있어 대기 1순위만 신청할 수 있습니다.");
        }
    }

    @Override
    protected void onEnrolled(Student student) {
        waitlist.remove(student.getId());
    }

    @Override
    public int joinWaitlist(Student student) {
        // 빈자리가 있어도 대기자가 남아 있으면 그 뒤에 줄을 서야 한다.
        if (!isFull() && waitlist.isEmpty()) {
            throw new RegistrationException(getName() + "은(는) 자리가 남아 있습니다. 바로 신청하세요.");
        }
        if (waitlist.contains(student.getId())) {
            throw new RegistrationException("이미 대기 중입니다. (대기 " + getWaitlistPosition(student) + "번)");
        }
        if (waitlist.size() >= MAX_WAITLIST) {
            throw new CapacityException(getName() + " 대기 인원(" + MAX_WAITLIST + "명)도 마감되었습니다.");
        }
        waitlist.add(student.getId());
        return waitlist.size();
    }

    @Override
    public void leaveWaitlist(Student student) {
        if (!waitlist.remove(student.getId())) {
            throw new RegistrationException(getName() + " 대기 명단에 없습니다.");
        }
    }

    @Override
    public int getWaitlistPosition(Student student) {
        return waitlist.indexOf(student.getId()) + 1;
    }

    @Override
    public int getWaitlistSize() {
        return waitlist.size();
    }

    @Override
    public CourseCategory category() {
        return CourseCategory.MAJOR_REQUIRED;
    }

    @Override
    public String getRequirementDescription() {
        return prerequisiteCodes.isEmpty() ? "선수과목 없음" : "선수과목 " + String.join(", ", prerequisiteCodes);
    }

    @Override
    public String getSeatStatus() {
        String status = super.getSeatStatus();
        return waitlist.isEmpty() ? status : status + " (대기 " + waitlist.size() + ")";
    }
}
